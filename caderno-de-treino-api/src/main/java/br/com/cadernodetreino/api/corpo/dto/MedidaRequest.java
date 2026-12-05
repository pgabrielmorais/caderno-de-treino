package br.com.cadernodetreino.api.corpo.dto;

import br.com.cadernodetreino.api.corpo.domain.Medidas;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Uma medição. Todos os valores são opcionais, mas ao menos um precisa vir.
 *
 * @param id opcional: id gerado pelo app (registro offline)
 */
public record MedidaRequest(
        UUID id,
        @NotNull @PastOrPresent LocalDate data,
        @DecimalMin("20") @DecimalMax("400") BigDecimal pesoKg,
        @DecimalMin("2") @DecimalMax("70") BigDecimal gorduraPct,
        @DecimalMin("20") @DecimalMax("300") BigDecimal cinturaCm,
        @DecimalMin("20") @DecimalMax("300") BigDecimal quadrilCm,
        @DecimalMin("20") @DecimalMax("300") BigDecimal peitoCm,
        @DecimalMin("10") @DecimalMax("100") BigDecimal bracoCm,
        @DecimalMin("20") @DecimalMax("150") BigDecimal coxaCm,
        @DecimalMin("10") @DecimalMax("100") BigDecimal panturrilhaCm,
        @Size(max = 500) String observacao) {

    public Medidas paraDominio() {
        return new Medidas(pesoKg, gorduraPct, cinturaCm, quadrilCm, peitoCm, bracoCm, coxaCm, panturrilhaCm,
                observacao);
    }
}
