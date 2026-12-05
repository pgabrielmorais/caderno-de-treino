package br.com.cadernodetreino.api.progressao.application;

import br.com.cadernodetreino.api.plano.dto.DivisaoResponse;

import java.time.DayOfWeek;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Regra do "treino do dia", isolada numa classe SEM Spring e SEM banco: recebe dados, devolve a
 * escolha. Por isso é trivial de testar (ver SeletorDeDivisaoTest), e o service só junta os dados.
 * <p>
 * Ordem de decisão:
 * <ol>
 *   <li>alguma divisão está agendada para este dia da semana → ela;</li>
 *   <li>senão, a divisão seguinte à última que o usuário treinou (A → B → C → A...);</li>
 *   <li>senão (nunca treinou este plano), a primeira divisão.</li>
 * </ol>
 */
public final class SeletorDeDivisao {

    public enum Motivo {
        /** A divisão tem este dia da semana na agenda. */
        AGENDADA_PARA_HOJE,
        /** Sem agenda: segue o rodízio a partir do último treino feito. */
        PROXIMA_DA_SEQUENCIA,
        /** Sem agenda e sem histórico neste plano: começa pela primeira. */
        INICIO_DO_CICLO,
        /** O plano tem agenda e hoje não é dia de treino. A divisão sugerida é a próxima, caso queira treinar mesmo assim. */
        DIA_DE_DESCANSO,
        /** O usuário escolheu a divisão (parâmetro divisaoId). */
        ESCOLHIDA_PELO_USUARIO,
        /** O usuário não tem plano ativo. */
        SEM_PLANO_ATIVO
    }

    public record Escolha(DivisaoResponse divisao, Motivo motivo) {
    }

    private SeletorDeDivisao() {
    }

    /**
     * @param divisoes        divisões do plano ativo
     * @param dia             dia da semana a considerar
     * @param ultimaDivisaoId divisão do último treino FINALIZADO deste plano (null = nunca treinou)
     * @return vazio se o plano não tem divisões
     */
    public static Optional<Escolha> escolher(List<DivisaoResponse> divisoes, DayOfWeek dia, UUID ultimaDivisaoId) {
        if (divisoes.isEmpty()) {
            return Optional.empty();
        }
        List<DivisaoResponse> ordenadas = divisoes.stream()
                .sorted(Comparator.comparingInt(DivisaoResponse::ordem))
                .toList();

        // 1) Agendada para hoje. Se houver mais de uma no mesmo dia, evita repetir a última feita.
        List<DivisaoResponse> agendadas = ordenadas.stream()
                .filter(d -> d.diasSemana().contains(dia))
                .toList();
        if (!agendadas.isEmpty()) {
            DivisaoResponse escolhida = agendadas.stream()
                    .filter(d -> !d.id().equals(ultimaDivisaoId))
                    .findFirst()
                    .orElse(agendadas.get(0));   // getFirst() só existe no Java 21+
            return Optional.of(new Escolha(escolhida, Motivo.AGENDADA_PARA_HOJE));
        }

        // 2) e 3) Rodízio: a próxima depois da última feita (o "% size" faz a volta: C → A)
        int indiceUltima = -1;
        for (int i = 0; i < ordenadas.size(); i++) {
            if (ordenadas.get(i).id().equals(ultimaDivisaoId)) {
                indiceUltima = i;
                break;
            }
        }
        DivisaoResponse proxima = ordenadas.get((indiceUltima + 1) % ordenadas.size());

        boolean planoTemAgenda = ordenadas.stream().anyMatch(d -> !d.diasSemana().isEmpty());
        Motivo motivo = planoTemAgenda ? Motivo.DIA_DE_DESCANSO
                : indiceUltima >= 0 ? Motivo.PROXIMA_DA_SEQUENCIA
                : Motivo.INICIO_DO_CICLO;
        return Optional.of(new Escolha(proxima, motivo));
    }
}
