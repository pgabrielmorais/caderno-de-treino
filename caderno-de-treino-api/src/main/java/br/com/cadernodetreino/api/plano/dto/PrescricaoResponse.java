package br.com.cadernodetreino.api.plano.dto;

import br.com.cadernodetreino.api.plano.domain.MetodoTreino;

import java.math.BigDecimal;
import java.util.UUID;

public record PrescricaoResponse(
        UUID id,
        int ordem,
        UUID exercicioId,
        String exercicioNome,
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
