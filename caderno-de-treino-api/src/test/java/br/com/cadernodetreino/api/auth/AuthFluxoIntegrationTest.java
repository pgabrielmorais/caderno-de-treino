package br.com.cadernodetreino.api.auth;

import br.com.cadernodetreino.api.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Fluxo completo contra Postgres real: cadastro → /me → refresh (rotação) → reuso detectado → login.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class AuthFluxoIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void fluxoCompletoDeAutenticacao() throws Exception {
        String email = "atleta-" + UUID.randomUUID() + "@exemplo.com";

        // cadastro
        String cadastro = mvc.perform(post("/api/v1/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Atleta", "email": "%s", "senha": "senhaForte123"}
                                """.formatted(email.toUpperCase())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        String access = JsonPath.read(cadastro, "$.accessToken");
        String refresh1 = JsonPath.read(cadastro, "$.refreshToken");

        // e-mail duplicado (mesmo com outra caixa)
        mvc.perform(post("/api/v1/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Outro", "email": "%s", "senha": "senhaForte123"}
                                """.formatted(email)))
                .andExpect(status().isConflict());

        // perfil com o access token
        mvc.perform(get("/api/v1/usuarios/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.unidadePeso").value("KG"))
                .andExpect(jsonPath("$.descansoPadraoSeg").value(90));

        mvc.perform(patch("/api/v1/usuarios/me").header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"unidadePeso": "LB", "descansoPadraoSeg": 120}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unidadePeso").value("LB"))
                .andExpect(jsonPath("$.descansoPadraoSeg").value(120))
                .andExpect(jsonPath("$.nome").value("Atleta"));

        // refresh: devolve um par novo
        String renovacao = mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"" + refresh1 + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String refresh2 = JsonPath.read(renovacao, "$.refreshToken");

        // reusar o refresh antigo = suspeita de roubo → 401 e todas as sessões revogadas
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"" + refresh1 + "\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"" + refresh2 + "\"}"))
                .andExpect(status().isUnauthorized());

        // login
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "senha": "senhaErrada"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized());
        String login = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "senha": "senhaForte123"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // logout invalida o refresh
        String refresh3 = JsonPath.read(login, "$.refreshToken");
        mvc.perform(post("/api/v1/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"" + refresh3 + "\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"" + refresh3 + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}
