package br.com.cadernodetreino.api.exercicio.dto;

import java.util.UUID;

/**
 * Visão mínima de um exercício, para OUTROS módulos (plano, sessao) mostrarem o nome sem conhecer
 * a entidade Exercicio. Faz parte da "API pública" do módulo exercicio.
 */
public record ExercicioResumo(UUID id, String nome) {
}
