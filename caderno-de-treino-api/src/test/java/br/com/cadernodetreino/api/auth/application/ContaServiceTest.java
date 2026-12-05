package br.com.cadernodetreino.api.auth.application;

import br.com.cadernodetreino.api.auth.domain.TokenRedefinicaoSenha;
import br.com.cadernodetreino.api.auth.infrastructure.RefreshTokenRepository;
import br.com.cadernodetreino.api.auth.infrastructure.TokenRedefinicaoRepository;
import br.com.cadernodetreino.api.shared.email.EnviadorEmail;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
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
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ContaServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-04T10:00:00Z");

    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final TokenRedefinicaoRepository tokens = mock(TokenRedefinicaoRepository.class);
    private final RefreshTokenRepository refreshTokens = mock(RefreshTokenRepository.class);
    private final TokenService tokenService = mock(TokenService.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final EnviadorEmail email = mock(EnviadorEmail.class);

    private ContaService service;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        service = new ContaService(usuarioService, tokens, refreshTokens, tokenService, passwordEncoder, email,
                Clock.fixed(AGORA, ZoneOffset.UTC), "http://app/redefinir");
        usuario = new Usuario("Ana", "ana@exemplo.com", "{bcrypt}hash");
        ReflectionTestUtils.setField(usuario, "id", UUID.randomUUID());
        when(tokenService.gerarRefreshToken()).thenReturn("tok");
        when(tokenService.hash(anyString())).thenAnswer(inv -> "hash:" + inv.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenAnswer(inv -> "{bcrypt}" + inv.getArgument(0));
    }

    @Test
    void esqueciSenhaGuardaSoOHashEEnviaOLink() {
        when(usuarioService.buscarPorEmail("ana@exemplo.com")).thenReturn(Optional.of(usuario));

        service.solicitarRedefinicao("ana@exemplo.com");

        ArgumentCaptor<TokenRedefinicaoSenha> salvo = ArgumentCaptor.forClass(TokenRedefinicaoSenha.class);
        verify(tokens).save(salvo.capture());
        assertThat(salvo.getValue().getTokenHash()).isEqualTo("hash:tok");
        assertThat(salvo.getValue().getExpiraEm()).isEqualTo(AGORA.plus(Duration.ofMinutes(30)));
        verify(email).enviar(eq("ana@exemplo.com"), anyString(), contains("http://app/redefinir?token=tok"));
    }

    @Test
    void emailInexistenteNaoFazNadaENaoDaErro() {
        when(usuarioService.buscarPorEmail(anyString())).thenReturn(Optional.empty());
        service.solicitarRedefinicao("ninguem@exemplo.com");
        verifyNoInteractions(email);
        verify(tokens, never()).save(any());
    }

    @Test
    void redefinirTrocaASenhaEDerrubaAsSessoes() {
        TokenRedefinicaoSenha t = new TokenRedefinicaoSenha(usuario.getId(), "hash:tok", AGORA.minusSeconds(60),
                AGORA.plusSeconds(600));
        when(tokens.findByTokenHash("hash:tok")).thenReturn(Optional.of(t));

        service.redefinirSenha("tok", "novaSenha123");

        assertThat(t.getUsadoEm()).isEqualTo(AGORA);
        verify(usuarioService).alterarSenha(usuario.getId(), "{bcrypt}novaSenha123");
        verify(refreshTokens).revogarTodosDoUsuario(usuario.getId(), AGORA);
    }

    @Test
    void linkExpiradoOuUsadoNaoFunciona() {
        TokenRedefinicaoSenha expirado = new TokenRedefinicaoSenha(usuario.getId(), "hash:tok",
                AGORA.minus(Duration.ofHours(1)), AGORA.minusSeconds(1));
        when(tokens.findByTokenHash("hash:tok")).thenReturn(Optional.of(expirado));

        assertThatThrownBy(() -> service.redefinirSenha("tok", "novaSenha123"))
                .isInstanceOf(RegraNegocioException.class).hasMessage(ContaService.LINK_INVALIDO);
        verify(usuarioService, never()).alterarSenha(any(), anyString());
    }

    @Test
    void excluirContaExigeASenhaCerta() {
        when(usuarioService.buscarPorId(usuario.getId())).thenReturn(usuario);
        when(passwordEncoder.matches("errada", "{bcrypt}hash")).thenReturn(false);
        when(passwordEncoder.matches("certa", "{bcrypt}hash")).thenReturn(true);

        assertThatThrownBy(() -> service.excluirConta(usuario.getId(), "errada"))
                .isInstanceOf(RegraNegocioException.class);
        verify(usuarioService, never()).excluir(any());

        service.excluirConta(usuario.getId(), "certa");
        verify(usuarioService).excluir(usuario.getId());
    }
}
