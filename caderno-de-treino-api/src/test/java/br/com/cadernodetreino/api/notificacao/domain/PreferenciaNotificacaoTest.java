package br.com.cadernodetreino.api.notificacao.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PreferenciaNotificacaoTest {

    private static final Instant ULTIMO_TREINO = Instant.parse("2026-12-01T10:00:00Z");

    @Test
    void avisaUmaVezPorPeriodoParado() {
        PreferenciaNotificacao p = PreferenciaNotificacao.padrao(UUID.randomUUID());   // 3 dias
        Instant doisDias = ULTIMO_TREINO.plus(Duration.ofDays(2));
        Instant tresDias = ULTIMO_TREINO.plus(Duration.ofDays(3));

        assertThat(p.deveAvisarInatividade(ULTIMO_TREINO, doisDias)).isFalse();
        assertThat(p.deveAvisarInatividade(ULTIMO_TREINO, tresDias)).isTrue();

        p.registrarAvisoInatividade(tresDias);
        assertThat(p.deveAvisarInatividade(ULTIMO_TREINO, tresDias.plus(Duration.ofDays(1)))).isFalse();

        // Treinou de novo e parou outra vez: volta a avisar
        Instant novoTreino = tresDias.plus(Duration.ofDays(1));
        assertThat(p.deveAvisarInatividade(novoTreino, novoTreino.plus(Duration.ofDays(3)))).isTrue();
    }

    @Test
    void respeitaQuemDesligou() {
        PreferenciaNotificacao p = PreferenciaNotificacao.padrao(UUID.randomUUID());
        p.alterar(false, 3);
        assertThat(p.deveAvisarInatividade(ULTIMO_TREINO, ULTIMO_TREINO.plus(Duration.ofDays(10)))).isFalse();
    }
}
