package br.com.cadernodetreino.api.notificacao.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * @param diaSemana    MONDAY, TUESDAY ... SUNDAY
 * @param horario      "18:30" (segundos são descartados)
 * @param fusoHorario  ex.: "America/Sao_Paulo"; se vazio, usa esse padrão
 * @param ativo        se vazio, true
 */
public record LembreteRequest(
        @NotNull DayOfWeek diaSemana,
        @NotNull LocalTime horario,
        @Size(max = 50) String fusoHorario,
        Boolean ativo) {
}
