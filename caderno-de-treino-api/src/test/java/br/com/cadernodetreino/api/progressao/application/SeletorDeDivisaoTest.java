package br.com.cadernodetreino.api.progressao.application;

import br.com.cadernodetreino.api.plano.dto.DivisaoResponse;
import br.com.cadernodetreino.api.progressao.application.SeletorDeDivisao.Escolha;
import br.com.cadernodetreino.api.progressao.application.SeletorDeDivisao.Motivo;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.assertj.core.api.Assertions.assertThat;

class SeletorDeDivisaoTest {

    private static DivisaoResponse divisao(String nome, int ordem, DayOfWeek... dias) {
        return new DivisaoResponse(UUID.randomUUID(), nome, ordem, List.of(dias), List.of());
    }

    private final DivisaoResponse a = divisao("A", 1);
    private final DivisaoResponse b = divisao("B", 2);
    private final DivisaoResponse c = divisao("C", 3);
    // Lista fora de ordem de propósito: o seletor deve ordenar por "ordem"
    private final List<DivisaoResponse> semAgenda = List.of(c, a, b);

    @Test
    void semHistoricoComecaPelaPrimeira() {
        Escolha e = SeletorDeDivisao.escolher(semAgenda, MONDAY, null).orElseThrow();
        assertThat(e.divisao()).isEqualTo(a);
        assertThat(e.motivo()).isEqualTo(Motivo.INICIO_DO_CICLO);
    }

    @Test
    void segueORodizioEVoltaParaOInicio() {
        assertThat(SeletorDeDivisao.escolher(semAgenda, MONDAY, a.id()).orElseThrow().divisao()).isEqualTo(b);
        Escolha depoisDeC = SeletorDeDivisao.escolher(semAgenda, MONDAY, c.id()).orElseThrow();
        assertThat(depoisDeC.divisao()).isEqualTo(a);
        assertThat(depoisDeC.motivo()).isEqualTo(Motivo.PROXIMA_DA_SEQUENCIA);
    }

    @Test
    void ultimaDivisaoQueNaoEhMaisDoPlanoReiniciaOCiclo() {
        Escolha e = SeletorDeDivisao.escolher(semAgenda, MONDAY, UUID.randomUUID()).orElseThrow();
        assertThat(e.divisao()).isEqualTo(a);
    }

    @Test
    void agendaDoDiaTemPrioridadeSobreORodizio() {
        DivisaoResponse segSex = divisao("A", 1, MONDAY, FRIDAY);
        DivisaoResponse qua = divisao("B", 2, WEDNESDAY);

        Escolha e = SeletorDeDivisao.escolher(List.of(segSex, qua), WEDNESDAY, qua.id()).orElseThrow();
        assertThat(e.divisao()).isEqualTo(qua);
        assertThat(e.motivo()).isEqualTo(Motivo.AGENDADA_PARA_HOJE);
    }

    @Test
    void diaForaDaAgendaEhDescansoMasSugereAProxima() {
        DivisaoResponse seg = divisao("A", 1, MONDAY);
        DivisaoResponse qua = divisao("B", 2, WEDNESDAY);

        Escolha e = SeletorDeDivisao.escolher(List.of(seg, qua), SUNDAY, seg.id()).orElseThrow();
        assertThat(e.motivo()).isEqualTo(Motivo.DIA_DE_DESCANSO);
        assertThat(e.divisao()).isEqualTo(qua);
    }

    @Test
    void planoSemDivisoesNaoTemSugestao() {
        assertThat(SeletorDeDivisao.escolher(List.of(), MONDAY, null)).isEmpty();
    }
}
