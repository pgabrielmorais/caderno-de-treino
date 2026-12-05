package br.com.cadernodetreino.api.estatistica.dto;

import br.com.cadernodetreino.api.estatistica.domain.TipoRecorde;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** @param valor kg (carga, 1RM, volume) ou repetições (REPS_MAXIMAS) */
public record RecordeResponse(
        UUID exercicioId,
        String exercicioNome,
        TipoRecorde tipo,
        BigDecimal valor,
        Instant alcancadoEm,
        UUID sessaoId) {
}
