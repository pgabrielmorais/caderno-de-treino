package br.com.cadernodetreino.api.notificacao.dto;

import br.com.cadernodetreino.api.notificacao.domain.PreferenciaNotificacao;

public record PreferenciaResponse(boolean avisarInatividade, int diasInatividade) {

    public static PreferenciaResponse de(PreferenciaNotificacao p) {
        return new PreferenciaResponse(p.isAvisarInatividade(), p.getDiasInatividade());
    }
}
