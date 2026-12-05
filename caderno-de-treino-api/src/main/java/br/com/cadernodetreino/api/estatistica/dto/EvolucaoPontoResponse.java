package br.com.cadernodetreino.api.estatistica.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Um treino no gráfico de evolução de um exercício.
 *
 * @param umRmEstimado melhor 1RM estimado do dia (Epley); null se todas as séries passaram de 12 reps
 * @param melhorSerie  ex.: "40 kg × 12"
 */
public record EvolucaoPontoResponse(
        LocalDate data,
        UUID sessaoId,
        BigDecimal cargaMaximaKg,
        BigDecimal umRmEstimado,
        BigDecimal volumeKg,
        int series,
        String melhorSerie) {
}
