package br.com.cadernodetreino.api.auth.application;

import br.com.cadernodetreino.api.auth.domain.RefreshToken;
import br.com.cadernodetreino.api.auth.infrastructure.RefreshTokenRepository;
import br.com.cadernodetreino.api.shared.exception.NaoAutenticadoException;
import br.com.cadernodetreino.api.shared.security.JwtProperties;
import br.com.cadernodetreino.api.usuario.application.UsuarioService;
import br.com.cadernodetreino.api.usuario.domain.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-01T10:00:00Z");

    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final RefreshTokenRepository repository = mock(RefreshTokenRepository.class);
    private final TokenService tokenService = mock(TokenService.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    private AuthService service;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties("teste", Duration.ofMinutes(15), Duration.ofDays(30), null, null);
        when(passwordEncoder.encode(anyString())).thenReturn("{bcrypt}falso");
        Clock relogio = Clock.fixed(AGORA, ZoneOffset.UTC);
        service = new AuthService(usuarioService, repository, tokenService, passwordEncoder, properties,
                new LimitadorDeTentativas(relogio), relogio);

        usuario = new Usuario("Ana", "ana@exemplo.com", "{bcrypt}hash");
        ReflectionTestUtils.setField(usuario, "id", UUID.randomUUID());

        when(tokenService.gerarAccessToken(any())).thenReturn("jwt");
        when(tokenService.gerarRefreshToken()).thenReturn("refresh-novo");
        when(tokenService.hash(anyString())).thenAnswer(inv -> "hash:" + inv.getArgument(0));
    }

    @Test
    void loginComSenhaCorretaEmiteTokensESalvaHashDoRefresh() {
        when(usuarioService.buscarPorEmail("ana@exemplo.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("segredo123", "{bcrypt}hash")).thenReturn(true);

        TokensEmitidos tokens = service.login("ana@exemplo.com", "segredo123", "127.0.0.1");

        assertThat(tokens).isEqualTo(new TokensEmitidos("jwt", 900, "refresh-novo"));
        ArgumentCaptor<RefreshToken> salvo = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(salvo.capture());
        assertThat(salvo.getValue().getTokenHash()).isEqualTo("hash:refresh-novo");
        assertThat(salvo.getValue().getUsuarioId()).isEqualTo(usuario.getId());
        assertThat(salvo.getValue().getExpiraEm()).isEqualTo(AGORA.plus(Duration.ofDays(30)));
    }

    @Test
    void loginComSenhaErradaFalha() {
        when(usuarioService.buscarPorEmail("ana@exemplo.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("errada", "{bcrypt}hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login("ana@exemplo.com", "errada", "127.0.0.1"))
                .isInstanceOf(NaoAutenticadoException.class)
                .hasMessage(AuthService.CREDENCIAIS_INVALIDAS);
        verify(repository, never()).save(any());
    }

    @Test
    void loginComEmailInexistenteAindaComparaSenhaParaNaoVazarTempo() {
        when(usuarioService.buscarPorEmail("x@exemplo.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login("x@exemplo.com", "qualquer", "127.0.0.1"))
                .isInstanceOf(NaoAutenticadoException.class)
                .hasMessage(AuthService.CREDENCIAIS_INVALIDAS);
        verify(passwordEncoder).matches("qualquer", "{bcrypt}falso");
    }

    @Test
    void renovarRevogaOTokenAtualEEmiteNovo() {
        RefreshToken atual = new RefreshToken(usuario.getId(), "hash:velho", AGORA.plus(Duration.ofDays(1)));
        when(repository.findByTokenHash("hash:velho")).thenReturn(Optional.of(atual));
        when(usuarioService.buscarPorId(usuario.getId())).thenReturn(usuario);

        TokensEmitidos tokens = service.renovar("velho");

        assertThat(tokens.refreshToken()).isEqualTo("refresh-novo");
        assertThat(atual.getRevogadoEm()).isEqualTo(AGORA);
        verify(repository, never()).revogarTodosDoUsuario(any(), any());
    }

    @Test
    void reusoDeTokenRevogadoEncerraTodasAsSessoes() {
        RefreshToken revogado = new RefreshToken(usuario.getId(), "hash:velho", AGORA.plus(Duration.ofDays(1)));
        revogado.revogar(AGORA.minusSeconds(60));
        when(repository.findByTokenHash("hash:velho")).thenReturn(Optional.of(revogado));

        assertThatThrownBy(() -> service.renovar("velho")).isInstanceOf(NaoAutenticadoException.class);
        verify(repository).revogarTodosDoUsuario(eq(usuario.getId()), eq(AGORA));
        verify(repository, never()).save(any());
    }

    @Test
    void tokenExpiradoNaoRenova() {
        RefreshToken expirado = new RefreshToken(usuario.getId(), "hash:velho", AGORA);
        when(repository.findByTokenHash("hash:velho")).thenReturn(Optional.of(expirado));

        assertThatThrownBy(() -> service.renovar("velho")).isInstanceOf(NaoAutenticadoException.class);
        verify(repository, never()).save(any());
        verify(repository, never()).revogarTodosDoUsuario(any(), any());
    }

    @Test
    void tokenDesconhecidoNaoRenova() {
        when(repository.findByTokenHash(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.renovar("inventado")).isInstanceOf(NaoAutenticadoException.class);
    }
}
