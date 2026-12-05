package br.com.cadernodetreino.api.notificacao.domain;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LembreteTest {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private Lembrete segundaAs1830() {
        Lembrete l = new Lembrete(UUID.randomUUID());
        l.configurar(DayOfWeek.MONDAY, LocalTime.of(18, 30, 45), SAO_PAULO, true);
        return l;
    }

    @Test
    void comparaNoFusoDoUsuario() {
        // 2026-12-07 é segunda. 18:30 em São Paulo (UTC-3) = 21:30 UTC
        Lembrete l = segundaAs1830();
        assertThat(l.getHorario()).isEqualTo(LocalTime.of(18, 30));   // segundos descartados
        assertThat(l.deveDispararEm(Instant.parse("2026-12-07T21:30:10Z"))).isTrue();
        assertThat(l.deveDispararEm(Instant.parse("2026-12-07T18:30:00Z"))).isFalse();
        assertThat(l.deveDispararEm(Instant.parse("2026-12-08T21:30:00Z"))).isFalse();   // terça
    }

    @Test
    void naoEnviaDuasVezesNoMesmoMinuto() {
        Lembrete l = segundaAs1830();
        Instant agora = Instant.parse("2026-12-07T21:30:00Z");
        l.registrarEnvio(agora);
        assertThat(l.deveDispararEm(agora.plusSeconds(30))).isFalse();
        // Na semana seguinte volta a disparar
        assertThat(l.deveDispararEm(agora.plus(java.time.Duration.ofDays(7)))).isTrue();
    }

    @Test
    void desativadoNaoDispara() {
        Lembrete l = new Lembrete(UUID.randomUUID());
        l.configurar(DayOfWeek.MONDAY, LocalTime.of(18, 30), SAO_PAULO, false);
        assertThat(l.deveDispararEm(Instant.parse("2026-12-07T21:30:00Z"))).isFalse();
    }
}
