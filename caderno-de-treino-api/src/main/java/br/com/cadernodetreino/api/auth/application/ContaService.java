package br.com.cadernodetreino.api.auth.application;

import br.com.cadernodetreino.api.auth.domain.TokenRedefinicaoSenha;
import br.com.cadernodetreino.api.auth.infrastructure.RefreshTokenRepository;
import br.com.cadernodetreino.api.auth.infrastructure.TokenRedefinicaoRepository;
import br.com.cadernodetreino.api.shared.email.EnviadorEmail;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import br.com.cadernodetreino.api.usuario.application.UsuarioService;
import br.com.cadernodetreino.api.usuario.domain.Usuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/** Gestão da conta: esqueci a senha, trocar a senha, excluir a conta. */
@Slf4j
@Service
public class ContaService {

    static final Duration VALIDADE_LINK = Duration.ofMinutes(30);
    static final String LINK_INVALIDO = "Link inválido ou expirado. Peça um novo.";

    private final UsuarioService usuarioService;
    private final TokenRedefinicaoRepository tokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final EnviadorEmail enviadorEmail;
    private final Clock clock;
    private final String urlRedefinicao;

    public ContaService(UsuarioService usuarioService,
                        TokenRedefinicaoRepository tokenRepository,
                        RefreshTokenRepository refreshTokenRepository,
                        TokenService tokenService,
                        PasswordEncoder passwordEncoder,
                        EnviadorEmail enviadorEmail,
                        Clock clock,
                        @Value("${app.conta.url-redefinicao-senha}") String urlRedefinicao) {
        this.usuarioService = usuarioService;
        this.tokenRepository = tokenRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.enviadorEmail = enviadorEmail;
        this.clock = clock;
        this.urlRedefinicao = urlRedefinicao;
    }

    /**
     * Envia o link por e-mail SE a conta existir. A resposta HTTP é a mesma nos dois casos
     * (202), para ninguém usar esta rota para descobrir quais e-mails têm conta.
     */
    @Transactional
    public void solicitarRedefinicao(String email) {
        usuarioService.buscarPorEmail(email).ifPresent(usuario -> {
            Instant agora = clock.instant();
            tokenRepository.invalidarPendentes(usuario.getId(), agora);

            // Mesmo gerador do refresh token: 256 bits aleatórios. No banco, só o hash.
            String token = tokenService.gerarRefreshToken();
            tokenRepository.save(new TokenRedefinicaoSenha(
                    usuario.getId(), tokenService.hash(token), agora, agora.plus(VALIDADE_LINK)));

            enviadorEmail.enviar(usuario.getEmail(), "Redefinição de senha - Caderno de Treino",
                    "Olá, " + usuario.getNome() + "!\n\n"
                            + "Para criar uma senha nova, acesse (válido por 30 minutos):\n"
                            + urlRedefinicao + "?token=" + token + "\n\n"
                            + "Se não foi você, ignore este e-mail: sua senha continua a mesma.");
        });
    }

    /** Troca a senha usando o link e encerra todas as sessões abertas (quem roubou a conta sai). */
    @Transactional
    public void redefinirSenha(String token, String novaSenha) {
        Instant agora = clock.instant();
        TokenRedefinicaoSenha registro = tokenRepository.findByTokenHash(tokenService.hash(token))
                .filter(t -> t.isValido(agora))
                .orElseThrow(() -> new RegraNegocioException(LINK_INVALIDO));

        registro.usar(agora);
        usuarioService.alterarSenha(registro.getUsuarioId(), passwordEncoder.encode(novaSenha));
        tokenRepository.invalidarPendentes(registro.getUsuarioId(), agora);
        refreshTokenRepository.revogarTodosDoUsuario(registro.getUsuarioId(), agora);
    }

    /** Troca a senha estando logado. Confere a atual e derruba as outras sessões. */
    @Transactional
    public void alterarSenha(UUID usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = conferirSenha(usuarioId, senhaAtual);
        usuarioService.alterarSenha(usuario.getId(), passwordEncoder.encode(novaSenha));
        refreshTokenRepository.revogarTodosDoUsuario(usuarioId, clock.instant());
    }

    @Transactional
    public void excluirConta(UUID usuarioId, String senha) {
        conferirSenha(usuarioId, senha);
        usuarioService.excluir(usuarioId);
        log.info("Conta {} excluída a pedido do usuário", usuarioId);
    }

    private Usuario conferirSenha(UUID usuarioId, String senha) {
        Usuario usuario = usuarioService.buscarPorId(usuarioId);
        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            // 422 e não 401: o token está certo; o 401 faria o app achar que a sessão caiu
            throw new RegraNegocioException("Senha atual incorreta.");
        }
        return usuario;
    }
}
