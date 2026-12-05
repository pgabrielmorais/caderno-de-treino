package br.com.cadernodetreino.api.shared.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa só o GlobalExceptionHandler, com um controller de mentira (sem Spring Boot, sem banco):
 * o standaloneSetup monta o Spring MVC mínimo em volta dele.
 */
class JsonInvalidoTest {

    record Item(UUID exercicioId) {
    }

    record Corpo(DayOfWeek dia, List<Item> itens) {
    }

    @RestController
    static class ControllerDeTeste {
        @PostMapping("/teste")
        void receber(@RequestBody Corpo corpo) {
        }
    }

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ControllerDeTeste())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void uuidInvalidoDizOCampoEOFormato() throws Exception {
        mvc.perform(post("/teste").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\": [{\"exercicioId\": \"ID_SUPINO_RETO_COM_BARRA\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O campo 'itens[0].exercicioId' tem um valor inválido."))
                .andExpect(jsonPath("$.erros['itens[0].exercicioId']").value(containsString("UUID")));
    }

    @Test
    void enumInvalidoListaOsValoresAceitos() throws Exception {
        mvc.perform(post("/teste").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dia\": \"SEGUNDA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.dia").value(containsString("MONDAY")));
    }

    @Test
    void jsonQuebradoApontaLinhaEColuna() throws Exception {
        mvc.perform(post("/teste").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dia\": \"MONDAY\" \"itens\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("JSON inválido"))
                .andExpect(jsonPath("$.detail").value(containsString("linha 1")));
    }
}
