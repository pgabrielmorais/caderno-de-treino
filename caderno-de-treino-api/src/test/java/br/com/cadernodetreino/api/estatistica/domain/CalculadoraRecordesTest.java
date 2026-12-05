package br.com.cadernodetreino.api.estatistica.domain;

import br.com.cadernodetreino.api.estatistica.domain.CalculadoraRecordes.Chave;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraRecordesTest {

    private static final Instant T = Instant.parse("2026-12-04T10:00:00Z");
    private final UUID supino = UUID.randomUUID();
    private final UUID barraFixa = UUID.randomUUID();

    private SerieAvaliada serie(UUID ex, int reps, String kg) {
        return new SerieAvaliada(UUID.randomUUID(), ex, reps, new BigDecimal(kg), T);
    }

    @Test
    void formulaDeEpley() {
        // 80 × (1 + 8/30) = 101,33
        assertThat(CalculadoraRecordes.umRmEstimado(new BigDecimal("80"), 8)).isEqualByComparingTo("101.33");
        assertThat(CalculadoraRecordes.umRmEstimado(new BigDecimal("100"), 1)).isEqualByComparingTo("100");
    }

    @Test
    void primeiroTreinoBateTodosOsRecordesAplicaveis() {
        List<NovoRecorde> novos = CalculadoraRecordes.novosRecordes(
                List.of(serie(supino, 10, "40"), serie(supino, 8, "45")), Map.of());

        assertThat(novos).extracting(NovoRecorde::tipo)
                .containsExactlyInAnyOrder(TipoRecorde.CARGA_MAXIMA, TipoRecorde.UM_RM_ESTIMADO, TipoRecorde.VOLUME_SERIE);
        assertThat(novos).filteredOn(r -> r.tipo() == TipoRecorde.CARGA_MAXIMA)
                .singleElement().extracting(NovoRecorde::valor).isEqualTo(new BigDecimal("45.00"));
    }

    @Test
    void soRegistraOQueSuperouAMarcaAnterior() {
        Map<Chave, BigDecimal> anteriores = Map.of(
                new Chave(supino, TipoRecorde.CARGA_MAXIMA), new BigDecimal("50"),
                new Chave(supino, TipoRecorde.VOLUME_SERIE), new BigDecimal("300"),
                new Chave(supino, TipoRecorde.UM_RM_ESTIMADO), new BigDecimal("70"));

        List<NovoRecorde> novos = CalculadoraRecordes.novosRecordes(List.of(serie(supino, 10, "40")), anteriores);

        // 40 kg < 50 (não), 400 > 300 (sim), 1RM 53,33 < 70 (não)
        assertThat(novos).extracting(NovoRecorde::tipo).containsExactly(TipoRecorde.VOLUME_SERIE);
    }

    @Test
    void semCargaContaRepeticoes() {
        List<NovoRecorde> novos = CalculadoraRecordes.novosRecordes(List.of(serie(barraFixa, 12, "0")), Map.of());
        assertThat(novos).extracting(NovoRecorde::tipo).containsExactly(TipoRecorde.REPS_MAXIMAS);
    }

    @Test
    void naoEstima1rmAcimaDe12Reps() {
        List<NovoRecorde> novos = CalculadoraRecordes.novosRecordes(List.of(serie(supino, 15, "30")), Map.of());
        assertThat(novos).extracting(NovoRecorde::tipo).doesNotContain(TipoRecorde.UM_RM_ESTIMADO);
    }
}
