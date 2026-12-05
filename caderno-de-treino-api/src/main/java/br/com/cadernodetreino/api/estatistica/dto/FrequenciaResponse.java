package br.com.cadernodetreino.api.estatistica.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Para o calendário estilo "heatmap" e a sequência (streak).
 *
 * @param diasTreinados        dias com pelo menos um treino finalizado
 * @param sequenciaSemanas     semanas seguidas (até a atual) com pelo menos um treino
 * @param mediaTreinosPorSemana média no período
 */
public record FrequenciaResponse(
        LocalDate de,
        LocalDate ate,
        List<LocalDate> diasTreinados,
        int totalTreinos,
        int sequenciaSemanas,
        double mediaTreinosPorSemana) {
}
