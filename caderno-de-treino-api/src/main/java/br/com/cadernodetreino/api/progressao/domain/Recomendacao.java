package br.com.cadernodetreino.api.progressao.domain;

import java.math.BigDecimal;

/** Resultado da calculadora: o que fazer no próximo treino deste exercício. */
public record Recomendacao(AcaoProgressao acao, BigDecimal cargaKg, int repsAlvo, String motivo,
                           int falhasConsecutivas) {
}
