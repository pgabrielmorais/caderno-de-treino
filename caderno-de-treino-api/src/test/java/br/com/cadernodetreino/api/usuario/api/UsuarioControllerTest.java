package br.com.cadernodetreino.api.usuario.api;

import br.com.cadernodetreino.api.shared.security.RsaKeyProvider;
import br.com.cadernodetreino.api.shared.security.SecurityConfig;
import br.com.cadernodetreino.api.usuario.application.UsuarioService;
import br.com.cadernodetreino.api.usuario.domain.UnidadePeso;
import br.com.cadernodetreino.api.usuario.domain.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
@Import({SecurityConfig.class, RsaKeyProvider.class})
class UsuarioControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UsuarioService usuarioService;

    @Test
    void semTokenDevolve401() throws Exception {
        mvc.perform(get("/api/v1/usuarios/me")).andExpect(status().isUnauthorized());
        verifyNoInteractions(usuarioService);
    }

    @Test
    void meDevolveOUsuarioDoToken() throws Exception {
        UUID id = UUID.randomUUID();
        Usuario usuario = new Usuario("Ana", "ana@exemplo.com", "hash");
        ReflectionTestUtils.setField(usuario, "id", id);
        when(usuarioService.buscarPorId(id)).thenReturn(usuario);

        mvc.perform(get("/api/v1/usuarios/me").with(jwt().jwt(j -> j.subject(id.toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("ana@exemplo.com"))
                .andExpect(jsonPath("$.unidadePeso").value("KG"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void patchAtualizaSoOsCamposEnviados() throws Exception {
        UUID id = UUID.randomUUID();
        Usuario usuario = new Usuario("Ana", "ana@exemplo.com", "hash");
        usuario.atualizarPerfil(null, UnidadePeso.LB, null);
        ReflectionTestUtils.setField(usuario, "id", id);
        when(usuarioService.atualizarPerfil(id, null, UnidadePeso.LB, null)).thenReturn(usuario);

        mvc.perform(patch("/api/v1/usuarios/me").with(jwt().jwt(j -> j.subject(id.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidadePeso\": \"LB\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unidadePeso").value("LB"))
                .andExpect(jsonPath("$.nome").value("Ana"));
    }

    @Test
    void patchComDescansoForaDoLimiteDevolve400() throws Exception {
        mvc.perform(patch("/api/v1/usuarios/me").with(jwt().jwt(j -> j.subject(UUID.randomUUID().toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descansoPadraoSeg\": 1000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.descansoPadraoSeg").exists());
        verifyNoInteractions(usuarioService);
    }
}
