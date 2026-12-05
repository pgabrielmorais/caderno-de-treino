package br.com.cadernodetreino.api.sessao.dto;

import br.com.cadernodetreino.api.sessao.domain.TipoSerie;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SerieResponse(
        UUID id,
        UUID exercicioId,
        String exercicioNome,
        UUID exercicioPrescritoId,
        int numero,
        TipoSerie tipo,
        int reps,
        BigDecimal cargaKg,
        Integer rir,
        Integer descansoRealSeg,
        Instant concluidaEm) {
}
