package br.com.cadernodetreino.api.corpo.dto;

import br.com.cadernodetreino.api.corpo.domain.MedidaCorporal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record MedidaResponse(
        UUID id,
        LocalDate data,
        BigDecimal pesoKg,
        BigDecimal gorduraPct,
        BigDecimal cinturaCm,
        BigDecimal quadrilCm,
        BigDecimal peitoCm,
        BigDecimal bracoCm,
        BigDecimal coxaCm,
        BigDecimal panturrilhaCm,
        String observacao) {

    public static MedidaResponse de(MedidaCorporal m) {
        return new MedidaResponse(m.getId(), m.getData(), m.getPesoKg(), m.getGorduraPct(), m.getCinturaCm(),
                m.getQuadrilCm(), m.getPeitoCm(), m.getBracoCm(), m.getCoxaCm(), m.getPanturrilhaCm(),
                m.getObservacao());
    }
}
