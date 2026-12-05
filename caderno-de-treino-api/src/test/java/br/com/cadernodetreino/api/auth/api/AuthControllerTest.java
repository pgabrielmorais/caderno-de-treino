package br.com.cadernodetreino.api.auth.api;

import br.com.cadernodetreino.api.auth.application.AuthService;
import br.com.cadernodetreino.api.auth.application.TokensEmitidos;
import br.com.cadernodetreino.api.shared.exception.ConflitoException;
import br.com.cadernodetreino.api.shared.exception.NaoAutenticadoException;
import br.com.cadernodetreino.api.shared.security.RsaKeyProvider;
import br.com.cadernodetreino.api.shared.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, RsaKeyProvider.class})
class AuthControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    AuthService authService;

    @Test
    void registrarDevolve201ComTokens() throws Exception {
        when(authService.registrar("Ana", "ana@exemplo.com", "senhaForte123"))
                .thenReturn(new TokensEmitidos("jwt", 900, "refresh"));

        mvc.perform(post("/api/v1/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Ana", "email": "ana@exemplo.com", "senha": "senhaForte123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("jwt"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.refreshToken").value("refresh"));
    }

    @Test
    void registrarComDadosInvalidosDevolve400ComErrosPorCampo() throws Exception {
        mvc.perform(post("/api/v1/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "", "email": "nao-e-email", "senha": "123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros.nome").exists())
                .andExpect(jsonPath("$.erros.email").exists())
                .andExpect(jsonPath("$.erros.senha").exists());
        verifyNoInteractions(authService);
    }

    @Test
    void emailDuplicadoDevolve409() throws Exception {
        when(authService.registrar(anyString(), anyString(), anyString()))
                .thenThrow(new ConflitoException("Já existe uma conta com este e-mail."));

        mvc.perform(post("/api/v1/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Ana", "email": "ana@exemplo.com", "senha": "senhaForte123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe uma conta com este e-mail."));
    }

    @Test
    void loginInvalidoDevolve401() throws Exception {
        when(authService.login(eq("ana@exemplo.com"), eq("errada"), anyString()))
                .thenThrow(new NaoAutenticadoException("E-mail ou senha inválidos."));

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "ana@exemplo.com", "senha": "errada"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Não autenticado"));
    }

    @Test
    void logoutDevolve204() throws Exception {
        mvc.perform(post("/api/v1/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"abc\"}"))
                .andExpect(status().isNoContent());
        verify(authService).logout("abc");
    }
}
