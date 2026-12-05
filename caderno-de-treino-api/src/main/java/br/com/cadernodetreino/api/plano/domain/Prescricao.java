package br.com.cadernodetreino.api.plano.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Objeto de valor com tudo o que define "como fazer" um exercício dentro de uma divisão.
 * <p>
 * Existe para o domínio não depender dos DTOs da API: o service converte o request neste record e
 * entrega para {@link ExercicioPrescrito#aplicar(int, Prescricao)}. Assim, evitamos um método com
 * 12 parâmetros soltos.
 */
public record Prescricao(
        UUID exercicioId,
        int series,
        int repsMin,
        int repsMax,
        BigDecimal cargaKg,
        int descansoSeg,
        Integer rirAlvo,
        MetodoTreino metodo,
        BigDecimal incrementoKg,
        Integer grupoConjugado,
        String observacao) {
}
