package br.com.cadernodetreino.api.sessao.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * "O que eu fiz neste exercício da última vez?" — mostrado na tela do treino ao lado de cada exercício,
 * para o usuário saber com que carga começar.
 */
public record UltimaExecucaoResponse(
        UUID exercicioId,
        String exercicioNome,
        UUID sessaoId,
        String sessaoNome,
        Instant data,
        List<SerieResponse> series) {
}
