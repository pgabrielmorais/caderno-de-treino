package br.com.cadernodetreino.api.progressao.domain;

import java.math.BigDecimal;

/** O que o plano pede para o exercício: N séries entre repsMin e repsMax, subindo incrementoKg por vez. */
public record MetaPrescrita(int series, int repsMin, int repsMax, BigDecimal incrementoKg) {
}
