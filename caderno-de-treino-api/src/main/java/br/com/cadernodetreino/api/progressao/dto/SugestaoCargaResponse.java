package br.com.cadernodetreino.api.progressao.dto;

import br.com.cadernodetreino.api.progressao.domain.AcaoProgressao;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Carga sugerida para um exercício do treino de hoje.
 *
 * @param cargaKg null quando não há base nenhuma (primeira vez, sem carga no plano)
 * @param acao    null quando ainda não existe sugestão calculada (veio do plano ou do último treino)
 * @param motivo  frase para mostrar ao usuário
 */
public record SugestaoCargaResponse(
        UUID exercicioPrescritoId,
        UUID exercicioId,
        String exercicioNome,
        int series,
        BigDecimal cargaKg,
        int repsAlvo,
        AcaoProgressao acao,
        String motivo) {
}
