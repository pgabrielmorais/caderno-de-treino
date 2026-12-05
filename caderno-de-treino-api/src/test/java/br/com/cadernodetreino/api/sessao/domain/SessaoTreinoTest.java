package br.com.cadernodetreino.api.sessao.domain;

import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SessaoTreinoTest {

    private static final Instant T0 = Instant.parse("2026-12-03T10:00:00Z");

    private final UUID supino = UUID.randomUUID();
    private final UUID remada = UUID.randomUUID();

    private SessaoTreino novaSessao() {
        return SessaoTreino.iniciar(null, UUID.randomUUID(), null, "Treino A", false, T0);
    }

    private static SerieExecutada registrar(SessaoTreino s, UUID exercicio, TipoSerie tipo, int reps, String kg) {
        // O id nasce junto com o objeto (EntidadeBase), não precisa de banco
        return s.registrarSerie(null, exercicio, null, tipo, reps, new BigDecimal(kg), null, null, T0.plusSeconds(60));
    }

    @Test
    void usaOsIdsGeradosPeloApp() {
        UUID idSessao = UUID.randomUUID();
        UUID idSerie = UUID.randomUUID();
        SessaoTreino s = SessaoTreino.iniciar(idSessao, UUID.randomUUID(), null, "Offline", false, T0);
        s.registrarSerie(idSerie, supino, null, TipoSerie.TRABALHO, 10, new BigDecimal("40"), null, null, T0.plusSeconds(90));

        assertThat(s.getId()).isEqualTo(idSessao);
        assertThat(s.possuiSerie(idSerie)).isTrue();
    }

    @Test
    void serieNaoPodeSerAnteriorAoInicioDoTreino() {
        SessaoTreino s = novaSessao();
        assertThatThrownBy(() -> s.registrarSerie(null, supino, null, TipoSerie.TRABALHO, 10, BigDecimal.TEN,
                null, null, T0.minusSeconds(60)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void numeraAsSeriesPorExercicio() {
        SessaoTreino s = novaSessao();
        assertThat(registrar(s, supino, TipoSerie.TRABALHO, 10, "40").getNumero()).isEqualTo(1);
        assertThat(registrar(s, remada, TipoSerie.TRABALHO, 10, "50").getNumero()).isEqualTo(1);
        assertThat(registrar(s, supino, TipoSerie.TRABALHO, 8, "42.5").getNumero()).isEqualTo(2);
    }

    @Test
    void naoRepeteNumeroDepoisDeRemoverSerieDoMeio() {
        SessaoTreino s = novaSessao();
        registrar(s, supino, TipoSerie.TRABALHO, 10, "40");
        SerieExecutada segunda = registrar(s, supino, TipoSerie.TRABALHO, 10, "40");
        registrar(s, supino, TipoSerie.TRABALHO, 10, "40");   // nº 3

        s.removerSerie(segunda.getId());

        // Usa o MAIOR número + 1 (4), e não a quantidade + 1 (3, que já existe)
        assertThat(registrar(s, supino, TipoSerie.TRABALHO, 10, "40").getNumero()).isEqualTo(4);
    }

    @Test
    void volumeIgnoraAquecimento() {
        SessaoTreino s = novaSessao();
        registrar(s, supino, TipoSerie.AQUECIMENTO, 15, "20");   // não conta
        registrar(s, supino, TipoSerie.TRABALHO, 10, "40");      // 400
        registrar(s, supino, TipoSerie.FALHA, 8, "40");          // 320

        assertThat(s.volumeTotalKg()).isEqualByComparingTo("720");
        assertThat(s.totalSeriesValidas()).isEqualTo(2);
    }

    @Test
    void naoFinalizaSemSeries() {
        assertThatThrownBy(() -> novaSessao().finalizar(T0.plusSeconds(3600), null, null))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void depoisDeFinalizadoNaoAceitaNovasSeries() {
        SessaoTreino s = novaSessao();
        registrar(s, supino, TipoSerie.TRABALHO, 10, "40");
        s.finalizar(T0.plusSeconds(3600), 8, "Bom treino");

        assertThat(s.isEmAndamento()).isFalse();
        assertThat(s.duracao().toMinutes()).isEqualTo(60);
        assertThatThrownBy(() -> registrar(s, supino, TipoSerie.TRABALHO, 10, "40"))
                .isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> s.finalizar(T0.plusSeconds(7200), null, null))
                .isInstanceOf(RegraNegocioException.class);
    }
}
