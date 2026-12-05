package br.com.cadernodetreino.api.sincronizacao.dto;

import br.com.cadernodetreino.api.exercicio.dto.ExercicioResponse;
import br.com.cadernodetreino.api.plano.dto.PlanoResponse;
import br.com.cadernodetreino.api.sessao.dto.SessaoResponse;

import java.time.Instant;
import java.util.List;

/**
 * Tudo o que mudou desde a última sincronização.
 *
 * @param proximoDesde valor para enviar como {@code desde} na PRÓXIMA chamada (guarde no app)
 * @param exercicios   catálogo + personalizados alterados (ativo = false → remover do app)
 * @param planos       planos completos criados ou alterados (substitua o plano inteiro no app)
 * @param sessoes      treinos completos criados ou alterados
 * @param excluidos    registros apagados (remova do app)
 */
public record SincronizacaoResponse(
        Instant proximoDesde,
        List<ExercicioResponse> exercicios,
        List<PlanoResponse> planos,
        List<SessaoResponse> sessoes,
        List<ExclusaoResponse> excluidos) {
}
