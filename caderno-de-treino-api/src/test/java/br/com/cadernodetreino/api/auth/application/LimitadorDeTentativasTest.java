package br.com.cadernodetreino.api.auth.application;

import br.com.cadernodetreino.api.shared.exception.MuitasTentativasException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LimitadorDeTentativasTest {

    /** Relógio que dá para adiantar no teste (o Clock.fixed é imutável). */
    private static final class RelogioAjustavel extends Clock {
        Instant agora = Instant.parse("2026-12-04T10:00:00Z");

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return agora; }
    }

    private final RelogioAjustavel relogio = new RelogioAjustavel();
    private final LimitadorDeTentativas limitador = new LimitadorDeTentativas(relogio);

    @Test
    void bloqueiaNaSextaTentativaEInformaQuantoEsperar() {
        for (int i = 0; i < LimitadorDeTentativas.MAXIMO; i++) {
            limitador.verificar("ana|ip");
            limitador.registrarFalha("ana|ip");
        }
        assertThatThrownBy(() -> limitador.verificar("ana|ip"))
                .isInstanceOfSatisfying(MuitasTentativasException.class,
                        e -> assertThat(e.getAguardar()).isEqualTo(Duration.ofMinutes(15)));
        // Outra chave (outro IP) não é afetada
        assertThatCode(() -> limitador.verificar("ana|outro-ip")).doesNotThrowAnyException();
    }

    @Test
    void liberaDepoisQueAJanelaPassa() {
        for (int i = 0; i < LimitadorDeTentativas.MAXIMO; i++) {
            limitador.registrarFalha("ana|ip");
        }
        relogio.agora = relogio.agora.plus(LimitadorDeTentativas.JANELA);
        assertThatCode(() -> limitador.verificar("ana|ip")).doesNotThrowAnyException();
    }

    @Test
    void loginCertoZeraAContagem() {
        for (int i = 0; i < LimitadorDeTentativas.MAXIMO; i++) {
            limitador.registrarFalha("ana|ip");
        }
        limitador.limpar("ana|ip");
        assertThatCode(() -> limitador.verificar("ana|ip")).doesNotThrowAnyException();
    }
}
