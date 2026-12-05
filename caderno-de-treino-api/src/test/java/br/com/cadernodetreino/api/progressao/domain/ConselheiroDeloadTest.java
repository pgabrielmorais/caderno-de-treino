package br.com.cadernodetreino.api.progressao.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ConselheiroDeloadTest {

    private static final Instant AGORA = Instant.parse("2026-12-04T12:00:00Z");

    @Test
    void sugereDepoisDasSemanasConfiguradas() {
        Instant seteSemanasAtras = AGORA.minus(Duration.ofDays(7 * 7));
        assertThat(ConselheiroDeload.avaliar(6, seteSemanasAtras, AGORA, 0)).isPresent();
        assertThat(ConselheiroDeload.avaliar(8, seteSemanasAtras, AGORA, 0)).isEmpty();
    }

    @Test
    void sugereQuandoVariosExerciciosEstagnam() {
        assertThat(ConselheiroDeload.avaliar(null, null, AGORA, 3)).isPresent();
        assertThat(ConselheiroDeload.avaliar(null, null, AGORA, 2)).isEmpty();
    }
}
