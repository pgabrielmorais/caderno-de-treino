package br.com.cadernodetreino.api.auth.application;

import br.com.cadernodetreino.api.auth.domain.RefreshToken;
import br.com.cadernodetreino.api.auth.infrastructure.RefreshTokenRepository;
import br.com.cadernodetreino.api.shared.exception.NaoAutenticadoException;
import br.com.cadernodetreino.api.shared.security.JwtProperties;
import br.com.cadernodetreino.api.usuario.application.UsuarioService;
import br.com.cadernodetreino.api.usuario.domain.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    static final String CREDENCIAIS_INVALIDAS = "E-mail ou senha inválidos.";
    static final String REFRESH_INVALIDO = "Sessão expirada. Faça login novamente.";

    private final UsuarioService usuarioService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties properties;
    private final LimitadorDeTentativas limitador;
    private final Clock clock;

    /** Hash usado quando o e-mail não existe, para o login levar o mesmo tempo nos dois casos. */
    private final String hashFalso;

    public AuthService(UsuarioService usuarioService,
                       RefreshTokenRepository refreshTokenRepository,
                       TokenService tokenService,
                       PasswordEncoder passwordEncoder,
                       JwtProperties properties,
                       LimitadorDeTentativas limitador,
                       Clock clock) {
        this.usuarioService = usuarioService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.limitador = limitador;
        this.clock = clock;
        this.hashFalso = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public TokensEmitidos registrar(String nome, String email, String senha) {
        Usuario usuario = usuarioService.criar(nome, email, passwordEncoder.encode(senha));
        return emitirTokens(usuario);
    }

    /**
     * @param origem IP de quem tenta: junto com o e-mail, forma a chave do limite de tentativas
     *               (5 erros em 15 min → 429). Assim um atacante não bloqueia a conta da vítima
     *               para quem está em outro IP.
     */
    @Transactional
    public TokensEmitidos login(String email, String senha, String origem) {
        String chave = Usuario.normalizarEmail(email) + "|" + origem;
        limitador.verificar(chave);

        Optional<Usuario> usuario = usuarioService.buscarPorEmail(email);
        if (usuario.isEmpty()) {
            passwordEncoder.matches(senha, hashFalso);
            limitador.registrarFalha(chave);
            throw new NaoAutenticadoException(CREDENCIAIS_INVALIDAS);
        }
        if (!passwordEncoder.matches(senha, usuario.get().getSenhaHash())) {
            limitador.registrarFalha(chave);
            throw new NaoAutenticadoException(CREDENCIAIS_INVALIDAS);
        }
        limitador.limpar(chave);
        return emitirTokens(usuario.get());
    }

    /**
     * Troca um refresh token válido por um par novo (rotação). Se um token já revogado for usado de novo,
     * provavelmente foi roubado: todas as sessões do usuário são encerradas.
     */
    @Transactional(noRollbackFor = NaoAutenticadoException.class)
    public TokensEmitidos renovar(String refreshToken) {
        RefreshToken atual = refreshTokenRepository.findByTokenHash(tokenService.hash(refreshToken))
                .orElseThrow(() -> new NaoAutenticadoException(REFRESH_INVALIDO));
        Instant agora = clock.instant();

        if (atual.isRevogado()) {
            refreshTokenRepository.revogarTodosDoUsuario(atual.getUsuarioId(), agora);
            throw new NaoAutenticadoException(REFRESH_INVALIDO);
        }
        if (atual.isExpirado(agora)) {
            throw new NaoAutenticadoException(REFRESH_INVALIDO);
        }

        atual.revogar(agora);
        return emitirTokens(usuarioService.buscarPorId(atual.getUsuarioId()));
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByTokenHash(tokenService.hash(refreshToken))
                .ifPresent(token -> token.revogar(clock.instant()));
    }

    private TokensEmitidos emitirTokens(Usuario usuario) {
        String refresh = tokenService.gerarRefreshToken();
        refreshTokenRepository.save(new RefreshToken(
                usuario.getId(),
                tokenService.hash(refresh),
                clock.instant().plus(properties.refreshTokenTtl())));
        return new TokensEmitidos(
                tokenService.gerarAccessToken(usuario),
                properties.accessTokenTtl().toSeconds(),
                refresh);
    }
}
