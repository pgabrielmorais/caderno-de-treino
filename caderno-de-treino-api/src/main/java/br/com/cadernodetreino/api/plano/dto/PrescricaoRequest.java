package br.com.cadernodetreino.api.plano.dto;

import br.com.cadernodetreino.api.plano.domain.MetodoTreino;
import br.com.cadernodetreino.api.plano.domain.Prescricao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Um exercício dentro de uma divisão.
 *
 * @param id             id de um exercício prescrito já existente (para editar), ou null para criar
 * @param cargaKg        opcional: vazio = "decido na hora", usando a última carga registrada
 * @param incrementoKg   quanto somar quando for hora de aumentar a carga (padrão 2,5 kg)
 * @param grupoConjugado mesmo número em dois exercícios = bi-set (feitos em sequência)
 */
public record PrescricaoRequest(
        UUID id,
        @NotNull UUID exercicioId,
        @NotNull @Min(1) @Max(20) Integer series,
        @NotNull @Min(1) @Max(100) Integer repsMin,
        @NotNull @Min(1) @Max(100) Integer repsMax,
        // @Digits(integer = 4, fraction = 2): até 9999,99 kg, com 2 casas decimais (igual ao NUMERIC(6,2))
        @DecimalMin("0") @Digits(integer = 4, fraction = 2) BigDecimal cargaKg,
        @NotNull @Min(0) @Max(900) Integer descansoSeg,
        @Min(0) @Max(10) Integer rirAlvo,
        MetodoTreino metodo,
        @DecimalMin("0.25") @Digits(integer = 3, fraction = 2) BigDecimal incrementoKg,
        @Min(1) @Max(20) Integer grupoConjugado,
        @Size(max = 500) String observacao) {

    /**
     * Validação que envolve DOIS campos. O Bean Validation trata métodos "isXxx()" como propriedades;
     * se devolver false, o erro aparece como "faixaDeRepsValida" na resposta 400.
     * {@code @Schema(hidden = true)}: não mostrar como campo no Swagger.
     */
    @Schema(hidden = true)
    @AssertTrue(message = "repsMax deve ser maior ou igual a repsMin")
    public boolean isFaixaDeRepsValida() {
        return repsMin == null || repsMax == null || repsMax >= repsMin;
    }

    public Prescricao paraDominio() {
        return new Prescricao(exercicioId, series, repsMin, repsMax, cargaKg, descansoSeg, rirAlvo, metodo,
                incrementoKg, grupoConjugado, observacao);
    }
}
