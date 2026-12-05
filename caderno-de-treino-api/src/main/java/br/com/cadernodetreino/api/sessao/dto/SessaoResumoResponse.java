package br.com.cadernodetreino.api.sessao.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Linha do histórico: sem a lista de séries, para a resposta ficar leve. */
public record SessaoResumoResponse(
        UUID id,
        UUID divisaoId,
        String nome,
        Instant inicio,
        Instant fim,
        Long duracaoMin,
        Integer rpeSessao,
        boolean deload,
        BigDecimal volumeTotalKg,
        long totalSeries,
        int totalExercicios) {
}
