package br.com.cadernodetreino.api.estatistica.infrastructure;

import br.com.cadernodetreino.api.estatistica.domain.TipoRecorde;

import java.math.BigDecimal;
import java.util.UUID;

/** Projeção: o melhor valor de um exercício num tipo de recorde (só as colunas necessárias). */
public record MelhorMarca(UUID exercicioId, TipoRecorde tipo, BigDecimal valor) {
}
