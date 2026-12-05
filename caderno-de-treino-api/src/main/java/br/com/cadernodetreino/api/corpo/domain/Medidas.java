package br.com.cadernodetreino.api.corpo.domain;

import java.math.BigDecimal;

/** Valores de uma medição (todos opcionais), passados ao domínio de uma vez. */
public record Medidas(
        BigDecimal pesoKg,
        BigDecimal gorduraPct,
        BigDecimal cinturaCm,
        BigDecimal quadrilCm,
        BigDecimal peitoCm,
        BigDecimal bracoCm,
        BigDecimal coxaCm,
        BigDecimal panturrilhaCm,
        String observacao) {

    public boolean vazia() {
        return pesoKg == null && gorduraPct == null && cinturaCm == null && quadrilCm == null && peitoCm == null
                && bracoCm == null && coxaCm == null && panturrilhaCm == null;
    }
}
