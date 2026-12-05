package br.com.cadernodetreino.api.sessao.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Um treino com todas as séries.
 *
 * @param atualizadoEm  última alteração (usado pela sincronização do app)
 * @param duracaoMin    null enquanto o treino está em andamento
 * @param volumeTotalKg soma de carga × reps, sem contar aquecimento
 * @param totalSeries   séries válidas (sem aquecimento)
 */
public record SessaoResponse(
        UUID id,
        Instant atualizadoEm,
        UUID divisaoId,
        String nome,
        Instant inicio,
        Instant fim,
        boolean emAndamento,
        Long duracaoMin,
        Integer rpeSessao,
        boolean deload,
        String observacao,
        BigDecimal volumeTotalKg,
        long totalSeries,
        List<SerieResponse> series) {
}
