package br.com.cadernodetreino.api.plano.dto;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

/** Também é usada pelo módulo sessao (treino do dia), por isso fica no pacote dto, público. */
public record DivisaoResponse(
        UUID id,
        String nome,
        int ordem,
        List<DayOfWeek> diasSemana,
        List<PrescricaoResponse> exercicios) {
}
