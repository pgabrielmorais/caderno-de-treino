package br.com.cadernodetreino.api.progressao.domain;

import java.math.BigDecimal;

/** O mínimo que a calculadora precisa saber de uma série de trabalho já feita. */
public record SerieRealizada(int reps, BigDecimal cargaKg) {
}
