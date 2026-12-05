package br.com.cadernodetreino.api.sessao.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Corpo OPCIONAL de POST /api/v1/sessoes/{id}/finalizar.
 *
 * @param rpeSessao "quão pesado foi o treino", de 1 a 10
 * @param fim       opcional: quando o treino terminou (finalizado offline). Padrão: agora
 */
public record FinalizarSessaoRequest(
        @Min(1) @Max(10) Integer rpeSessao,
        @Size(max = 1000) String observacao,
        Instant fim) {

    /** "Objeto nulo": usado quando a requisição vem sem corpo, para evitar ifs de null no service. */
    public static final FinalizarSessaoRequest VAZIO = new FinalizarSessaoRequest(null, null, null);
}
