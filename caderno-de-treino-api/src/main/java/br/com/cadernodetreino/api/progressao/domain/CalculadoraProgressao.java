package br.com.cadernodetreino.api.progressao.domain;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * <b>Progressão dupla</b>, o método mais usado em hipertrofia: primeiro você sobe as REPETIÇÕES até o
 * topo da faixa; quando consegue o topo em todas as séries, sobe a CARGA e volta para o mínimo da faixa.
 * <p>
 * Exemplo com faixa 8–12, 3 séries e incremento de 2,5 kg:
 * <pre>
 *   40 kg: 12, 12, 12  → AUMENTAR para 42,5 kg, meta 8 reps
 *   40 kg: 12, 11, 10  → MANTER 40 kg, meta 11 reps (a menor + 1)
 *   40 kg:  9,  7,  6  → MANTER (1ª vez abaixo de 8); se repetir no próximo treino → REDUZIR para 37,5 kg
 * </pre>
 * Classe pura (sem Spring, sem banco): fácil de testar e de entender isoladamente.
 */
public final class CalculadoraProgressao {

    /** Quantos treinos seguidos abaixo do mínimo antes de sugerir reduzir. */
    static final int FALHAS_PARA_REDUZIR = 2;

    private CalculadoraProgressao() {
    }

    /**
     * @param meta              o que o plano prescreve
     * @param seriesDeTrabalho  séries feitas no treino (sem aquecimento)
     * @param falhasAnteriores  treinos seguidos abaixo do mínimo antes deste
     * @return vazio se o exercício não foi feito neste treino
     */
    public static Optional<Recomendacao> calcular(MetaPrescrita meta, List<SerieRealizada> seriesDeTrabalho,
                                                  int falhasAnteriores) {
        if (seriesDeTrabalho.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal carga = seriesDeTrabalho.stream().map(SerieRealizada::cargaKg)
                .max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        int menorReps = seriesDeTrabalho.stream().mapToInt(SerieRealizada::reps).min().orElse(0);
        boolean fezTodasAsSeries = seriesDeTrabalho.size() >= meta.series();

        if (fezTodasAsSeries && menorReps >= meta.repsMax()) {
            BigDecimal nova = carga.add(meta.incrementoKg());
            return Optional.of(new Recomendacao(AcaoProgressao.AUMENTAR, nova, meta.repsMin(),
                    "Você fez " + meta.repsMax() + "+ reps em todas as séries com " + kg(carga)
                            + ". Suba para " + kg(nova) + " e volte para " + meta.repsMin() + " reps.", 0));
        }

        if (menorReps < meta.repsMin()) {
            int falhas = falhasAnteriores + 1;
            if (falhas >= FALHAS_PARA_REDUZIR) {
                BigDecimal nova = carga.subtract(meta.incrementoKg()).max(BigDecimal.ZERO);
                return Optional.of(new Recomendacao(AcaoProgressao.REDUZIR, nova, meta.repsMin(),
                        "Abaixo de " + meta.repsMin() + " reps em " + falhas + " treinos seguidos. Reduza para "
                                + kg(nova) + ".", 0));
            }
            return Optional.of(new Recomendacao(AcaoProgressao.MANTER, carga, meta.repsMin(),
                    "Ficou abaixo de " + meta.repsMin() + " reps. Mantenha " + kg(carga) + " e tente de novo.",
                    falhas));
        }

        int alvo = Math.min(meta.repsMax(), menorReps + 1);
        return Optional.of(new Recomendacao(AcaoProgressao.MANTER, carga, alvo,
                "Mantenha " + kg(carga) + " e busque " + alvo + " reps em todas as séries.", 0));
    }

    /** 42.50 → "42,5 kg" */
    static String kg(BigDecimal valor) {
        return valor.stripTrailingZeros().toPlainString().replace('.', ',') + " kg";
    }
}
