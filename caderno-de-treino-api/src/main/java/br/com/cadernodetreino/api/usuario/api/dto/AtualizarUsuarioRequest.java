package br.com.cadernodetreino.api.usuario.api.dto;

import br.com.cadernodetreino.api.usuario.domain.UnidadePeso;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Todos os campos são opcionais: só o que vier preenchido é alterado. */
public record AtualizarUsuarioRequest(
        @Size(min = 1, max = 100)
        @Pattern(regexp = ".*\\S.*", message = "não pode ficar em branco")
        String nome,

        UnidadePeso unidadePeso,

        @Min(0) @Max(900)
        Integer descansoPadraoSeg) {
}
