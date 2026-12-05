package br.com.cadernodetreino.api.notificacao.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** @param diasInatividade depois de quantos dias sem treinar mandar o aviso (2 a 30) */
public record PreferenciaRequest(
        @NotNull Boolean avisarInatividade,
        @NotNull @Min(2) @Max(30) Integer diasInatividade) {
}
