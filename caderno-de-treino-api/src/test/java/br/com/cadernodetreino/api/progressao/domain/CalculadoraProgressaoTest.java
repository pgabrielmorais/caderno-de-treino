package br.com.cadernodetreino.api.progressao.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraProgressaoTest {

    /** 3 séries de 8 a 12 reps, subindo 2,5 kg. */
    private static final MetaPrescrita META = new MetaPrescrita(3, 8, 12, new BigDecimal("2.5"));

    private static List<SerieRealizada> series(String kg, int... reps) {
        return java.util.Arrays.stream(reps).mapToObj(r -> new SerieRealizada(r, new BigDecimal(kg))).toList();
    }

    @Test
    void topoDaFaixaEmTodasAsSeriesAumentaACarga() {
        Recomendacao r = CalculadoraProgressao.calcular(META, series("40", 12, 12, 13), 0).orElseThrow();
        assertThat(r.acao()).isEqualTo(AcaoProgressao.AUMENTAR);
        assertThat(r.cargaKg()).isEqualByComparingTo("42.5");
        assertThat(r.repsAlvo()).isEqualTo(8);
        assertThat(r.motivo()).contains("42,5 kg");
    }

    @Test
    void naoAumentaSeFaltouSerie() {
        Recomendacao r = CalculadoraProgressao.calcular(META, series("40", 12, 12), 0).orElseThrow();
        assertThat(r.acao()).isEqualTo(AcaoProgressao.MANTER);
    }

    @Test
    void dentroDaFaixaMantemEBuscaUmaRepAMais() {
        Recomendacao r = CalculadoraProgressao.calcular(META, series("40", 12, 11, 10), 0).orElseThrow();
        assertThat(r.acao()).isEqualTo(AcaoProgressao.MANTER);
        assertThat(r.repsAlvo()).isEqualTo(11);
        assertThat(r.falhasConsecutivas()).isZero();
    }

    @Test
    void abaixoDoMinimoUmaVezMantemEContaAFalha() {
        Recomendacao r = CalculadoraProgressao.calcular(META, series("40", 9, 7, 6), 0).orElseThrow();
        assertThat(r.acao()).isEqualTo(AcaoProgressao.MANTER);
        assertThat(r.falhasConsecutivas()).isEqualTo(1);
    }

    @Test
    void abaixoDoMinimoDuasVezesSeguidasReduz() {
        Recomendacao r = CalculadoraProgressao.calcular(META, series("40", 9, 7, 6), 1).orElseThrow();
        assertThat(r.acao()).isEqualTo(AcaoProgressao.REDUZIR);
        assertThat(r.cargaKg()).isEqualByComparingTo("37.5");
        assertThat(r.falhasConsecutivas()).isZero();
    }

    @Test
    void exercicioNaoFeitoNaoGeraSugestao() {
        assertThat(CalculadoraProgressao.calcular(META, List.of(), 0)).isEmpty();
    }
}
