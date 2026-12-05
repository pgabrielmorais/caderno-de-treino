package br.com.cadernodetreino.api.estatistica.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Descobre quais recordes um treino bateu. Classe pura: recebe as séries e as melhores marcas
 * anteriores, devolve os recordes novos.
 */
public final class CalculadoraRecordes {

    /** Acima disso a fórmula de Epley perde precisão, então não estimamos 1RM. */
    static final int REPS_MAX_PARA_1RM = 12;

    private CalculadoraRecordes() {
    }

    /** Chave "exercício + tipo de recorde". */
    public record Chave(UUID exercicioId, TipoRecorde tipo) {
    }

    /**
     * Fórmula de Epley: 1RM ≈ carga × (1 + reps / 30).
     * Ex.: 80 kg × 8 reps → 80 × (1 + 8/30) = 101,33 kg.
     */
    public static BigDecimal umRmEstimado(BigDecimal carga, int reps) {
        if (reps == 1) {
            return carga.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal fator = BigDecimal.ONE.add(BigDecimal.valueOf(reps).divide(BigDecimal.valueOf(30), 6, RoundingMode.HALF_UP));
        return carga.multiply(fator).setScale(2, RoundingMode.HALF_UP);
    }

    /** Os valores que cada série gera para cada tipo de recorde (as que não se aplicam ficam de fora). */
    static Map<TipoRecorde, BigDecimal> valores(SerieAvaliada s) {
        Map<TipoRecorde, BigDecimal> v = new HashMap<>();
        if (s.reps() <= 0) {
            return v;
        }
        if (s.cargaKg().signum() > 0) {
            v.put(TipoRecorde.CARGA_MAXIMA, s.cargaKg().setScale(2, RoundingMode.HALF_UP));
            v.put(TipoRecorde.VOLUME_SERIE, s.cargaKg().multiply(BigDecimal.valueOf(s.reps())).setScale(2, RoundingMode.HALF_UP));
            if (s.reps() <= REPS_MAX_PARA_1RM) {
                v.put(TipoRecorde.UM_RM_ESTIMADO, umRmEstimado(s.cargaKg(), s.reps()));
            }
        } else {
            v.put(TipoRecorde.REPS_MAXIMAS, BigDecimal.valueOf(s.reps()).setScale(2, RoundingMode.HALF_UP));
        }
        return v;
    }

    /**
     * @param series    séries de trabalho do treino (sem aquecimento)
     * @param melhores  melhor marca anterior de cada exercício + tipo (ausente = nunca registrou)
     * @return no máximo um recorde por exercício + tipo: o melhor do treino, se superou o anterior
     */
    public static List<NovoRecorde> novosRecordes(Collection<SerieAvaliada> series, Map<Chave, BigDecimal> melhores) {
        Map<Chave, NovoRecorde> melhoresDoTreino = new HashMap<>();
        for (SerieAvaliada s : series) {
            valores(s).forEach((tipo, valor) -> {
                Chave chave = new Chave(s.exercicioId(), tipo);
                NovoRecorde atual = melhoresDoTreino.get(chave);
                if (atual == null || valor.compareTo(atual.valor()) > 0) {
                    melhoresDoTreino.put(chave, new NovoRecorde(s.exercicioId(), s.serieId(), tipo, valor, s.concluidaEm()));
                }
            });
        }
        List<NovoRecorde> novos = new ArrayList<>();
        melhoresDoTreino.forEach((chave, candidato) -> {
            BigDecimal anterior = melhores.get(chave);
            if (anterior == null || candidato.valor().compareTo(anterior) > 0) {
                novos.add(candidato);
            }
        });
        novos.sort(Comparator.comparing((NovoRecorde r) -> r.exercicioId().toString()).thenComparing(NovoRecorde::tipo));
        return novos;
    }
}
