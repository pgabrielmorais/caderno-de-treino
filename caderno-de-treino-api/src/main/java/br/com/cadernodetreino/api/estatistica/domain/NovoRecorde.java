package br.com.cadernodetreino.api.estatistica.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record NovoRecorde(UUID exercicioId, UUID serieId, TipoRecorde tipo, BigDecimal valor, Instant alcancadoEm) {
}
