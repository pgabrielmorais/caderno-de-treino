package br.com.cadernodetreino.api.sessao.dto;

import br.com.cadernodetreino.api.sessao.domain.TipoSerie;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Registro de uma série (POST /api/v1/sessoes/{id}/series).
 *
 * @param id                   opcional: id gerado pelo app. Reenviar a mesma série não a duplica
 * @param exercicioPrescritoId linha do plano que está sendo executada; null = exercício extra
 * @param tipo                 se vazio, TRABALHO
 * @param cargaKg              0 = peso do corpo (barra fixa, flexão...)
 * @param concluidaEm          opcional: quando a série foi feita (registro offline). Padrão: agora
 */
public record SerieRequest(
        UUID id,
        @NotNull UUID exercicioId,
        UUID exercicioPrescritoId,
        TipoSerie tipo,
        @NotNull @Min(0) @Max(200) Integer reps,
        @NotNull @DecimalMin("0") @Digits(integer = 4, fraction = 2) BigDecimal cargaKg,
        @Min(0) @Max(10) Integer rir,
        @Min(0) @Max(3600) Integer descansoRealSeg,
        Instant concluidaEm) {

    public TipoSerie tipoOuPadrao() {
        return tipo == null ? TipoSerie.TRABALHO : tipo;
    }
}
