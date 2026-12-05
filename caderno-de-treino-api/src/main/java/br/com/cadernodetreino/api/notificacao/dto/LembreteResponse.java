package br.com.cadernodetreino.api.notificacao.dto;

import br.com.cadernodetreino.api.notificacao.domain.Lembrete;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public record LembreteResponse(UUID id, DayOfWeek diaSemana, LocalTime horario, String fusoHorario, boolean ativo) {

    public static LembreteResponse de(Lembrete l) {
        return new LembreteResponse(l.getId(), l.getDia(), l.getHorario(), l.getFusoHorario(), l.isAtivo());
    }
}
