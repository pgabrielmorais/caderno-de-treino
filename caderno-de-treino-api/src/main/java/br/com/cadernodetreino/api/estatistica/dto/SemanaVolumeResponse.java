package br.com.cadernodetreino.api.estatistica.dto;

import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscular;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Uma semana de treino.
 *
 * @param inicioSemana   segunda-feira da semana
 * @param seriesPorGrupo séries válidas por músculo: músculo principal conta 1, secundário conta 0,5
 * @param volumeKg       soma de carga × reps (sem aquecimento)
 */
public record SemanaVolumeResponse(
        LocalDate inicioSemana,
        int treinos,
        BigDecimal volumeKg,
        Map<GrupoMuscular, BigDecimal> seriesPorGrupo) {
}
