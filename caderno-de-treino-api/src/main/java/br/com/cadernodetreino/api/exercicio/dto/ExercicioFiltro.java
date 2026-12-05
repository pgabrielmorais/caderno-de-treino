package br.com.cadernodetreino.api.exercicio.dto;

import br.com.cadernodetreino.api.exercicio.domain.Equipamento;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscular;

/**
 * Filtros da listagem, vindos da query string: /exercicios?grupo=PEITO&equipamento=HALTER&q=supino
 * <p>
 * O Spring preenche um record a partir dos parâmetros da URL quando ele é recebido no controller sem
 * {@code @RequestBody}. Todos opcionais.
 *
 * @param grupo                  músculo trabalhado (principal ou secundário)
 * @param equipamento            equipamento usado
 * @param q                      trecho do nome
 * @param somentePersonalizados  true = só os exercícios criados pelo usuário
 */
public record ExercicioFiltro(GrupoMuscular grupo, Equipamento equipamento, String q, Boolean somentePersonalizados) {

    public boolean apenasPersonalizados() {
        return Boolean.TRUE.equals(somentePersonalizados);
    }
}
