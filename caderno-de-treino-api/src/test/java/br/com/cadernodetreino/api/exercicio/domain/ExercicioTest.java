package br.com.cadernodetreino.api.exercicio.domain;

import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Teste de domínio puro: sem Spring, sem banco, roda em milissegundos. */
class ExercicioTest {

    private static final Equipamento EQUIPAMENTO = Equipamento.values()[0];
    private static final TipoExercicio TIPO = TipoExercicio.values()[0];
    private static final GrupoMuscular GRUPO_A = GrupoMuscular.values()[0];
    private static final GrupoMuscular GRUPO_B = GrupoMuscular.values()[1];

    private final UUID dono = UUID.randomUUID();

    @Test
    void personalizadoPertenceAoDonoENaoEhVisivelParaOutros() {
        Exercicio e = Exercicio.personalizado(dono, "  Supino do João  ", EQUIPAMENTO, TIPO, null,
                List.of(new GrupoMuscularAlvo(GRUPO_A, true)));

        assertThat(e.getNome()).isEqualTo("Supino do João");   // trim aplicado
        assertThat(e.isGlobal()).isFalse();
        assertThat(e.pertenceA(dono)).isTrue();
        assertThat(e.visivelPara(UUID.randomUUID())).isFalse();
        assertThat(e.isAtivo()).isTrue();
    }

    @Test
    void exigeAoMenosUmGrupoPrincipal() {
        assertThatThrownBy(() -> Exercicio.personalizado(dono, "X", EQUIPAMENTO, TIPO, null,
                List.of(new GrupoMuscularAlvo(GRUPO_A, false))))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoAceitaOMesmoGrupoDuasVezes() {
        assertThatThrownBy(() -> Exercicio.personalizado(dono, "X", EQUIPAMENTO, TIPO, null,
                List.of(new GrupoMuscularAlvo(GRUPO_A, true), new GrupoMuscularAlvo(GRUPO_A, false))))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void desativarEhExclusaoLogica() {
        Exercicio e = Exercicio.personalizado(dono, "X", EQUIPAMENTO, TIPO, null,
                List.of(new GrupoMuscularAlvo(GRUPO_A, true), new GrupoMuscularAlvo(GRUPO_B, false)));
        e.desativar();
        assertThat(e.isAtivo()).isFalse();
        assertThat(e.getGrupos()).hasSize(2);
    }
}
