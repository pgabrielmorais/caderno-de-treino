package br.com.cadernodetreino.api.estatistica.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Uma série de trabalho, no formato que a calculadora de recordes entende. */
public record SerieAvaliada(UUID serieId, UUID exercicioId, int reps, BigDecimal cargaKg, Instant concluidaEm) {
}
