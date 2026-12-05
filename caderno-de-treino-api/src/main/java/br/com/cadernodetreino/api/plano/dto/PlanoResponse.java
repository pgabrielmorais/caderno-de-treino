package br.com.cadernodetreino.api.plano.dto;

import br.com.cadernodetreino.api.plano.domain.ObjetivoTreino;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * @param versao       muda a cada alteração; envie de volta no PUT para a API detectar edição concorrente
 * @param atualizadoEm última alteração (o app usa para a sincronização)
 */
public record PlanoResponse(
        UUID id,
        long versao,
        Instant atualizadoEm,
        String nome,
        ObjetivoTreino objetivo,
        String descricao,
        boolean ativo,
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer semanasAteDeload,
        List<DivisaoResponse> divisoes,
        Instant criadoEm) {
}
