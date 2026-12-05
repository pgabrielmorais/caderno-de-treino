package br.com.cadernodetreino.api.progressao.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Decide se é hora de uma semana de <b>deload</b> (descarga: ~60% do volume para o corpo recuperar).
 * Dois gatilhos, como descrito na arquitetura:
 * <ol>
 *   <li>passaram {@code semanasAteDeload} semanas desde o último deload (ou desde o início do plano);</li>
 *   <li>a carga estagnou em vários exercícios ao mesmo tempo.</li>
 * </ol>
 */
public final class ConselheiroDeload {

    /** A partir de quantos exercícios estagnados o deload é sugerido. */
    static final int EXERCICIOS_ESTAGNADOS = 3;

    private ConselheiroDeload() {
    }

    /**
     * @param semanasAteDeload configuração do plano (null = sem deload programado)
     * @param referencia       último deload, ou início do plano
     * @param estagnados       exercícios do plano que ficaram abaixo da meta no último treino
     * @return o motivo, se for hora de deload
     */
    public static Optional<String> avaliar(Integer semanasAteDeload, Instant referencia, Instant agora, long estagnados) {
        if (semanasAteDeload != null && referencia != null) {
            long semanas = Duration.between(referencia, agora).toDays() / 7;
            if (semanas >= semanasAteDeload) {
                return Optional.of("Já são " + semanas + " semanas de treino pesado. Faça uma semana de deload "
                        + "(cerca de 60% das séries, mesma carga).");
            }
        }
        if (estagnados >= EXERCICIOS_ESTAGNADOS) {
            return Optional.of("A carga estagnou em " + estagnados + " exercícios. Uma semana de deload "
                    + "costuma destravar a progressão.");
        }
        return Optional.empty();
    }
}
