package br.com.cadernodetreino.api.sessao.dto;

import br.com.cadernodetreino.api.sessao.domain.TipoSerie;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Corrige uma série já registrada (PUT .../series/{serieId}).
 * Não tem exercicioId: trocar o exercício de uma série é apagar e registrar de novo.
 */
public record CorrecaoSerieRequest(
        TipoSerie tipo,
        @NotNull @Min(0) @Max(200) Integer reps,
        @NotNull @DecimalMin("0") @Digits(integer = 4, fraction = 2) BigDecimal cargaKg,
        @Min(0) @Max(10) Integer rir,
        @Min(0) @Max(3600) Integer descansoRealSeg) {

    public TipoSerie tipoOuPadrao() {
        return tipo == null ? TipoSerie.TRABALHO : tipo;
    }
}
