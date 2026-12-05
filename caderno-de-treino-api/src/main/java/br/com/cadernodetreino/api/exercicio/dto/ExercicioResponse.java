package br.com.cadernodetreino.api.exercicio.dto;

import br.com.cadernodetreino.api.exercicio.domain.Equipamento;
import br.com.cadernodetreino.api.exercicio.domain.Exercicio;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscular;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscularAlvo;
import br.com.cadernodetreino.api.exercicio.domain.TipoExercicio;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * @param versao        envie de volta no PUT para a API detectar edição concorrente
 * @param ativo         false = excluído (só aparece na sincronização, para o app remover)
 * @param personalizado true = criado pelo usuário (pode editar/excluir); false = catálogo global
 */
public record ExercicioResponse(
        UUID id,
        long versao,
        String nome,
        Equipamento equipamento,
        TipoExercicio tipo,
        String instrucoes,
        boolean ativo,
        boolean personalizado,
        List<GrupoMuscular> gruposPrincipais,
        List<GrupoMuscular> gruposSecundarios) {

    public static ExercicioResponse de(Exercicio e) {
        return new ExercicioResponse(
                e.getId(),
                e.getVersao() == null ? 0 : e.getVersao(),
                e.getNome(),
                e.getEquipamento(),
                e.getTipo(),
                e.getInstrucoes(),
                e.isAtivo(),
                !e.isGlobal(),
                grupos(e, true),
                grupos(e, false));
    }

    private static List<GrupoMuscular> grupos(Exercicio e, boolean principal) {
        return e.getGrupos().stream()
                .filter(g -> g.isPrincipal() == principal)
                .map(GrupoMuscularAlvo::getGrupoMuscular)
                .sorted(Comparator.naturalOrder())   // ordem de declaração do enum: resposta estável
                .toList();
    }
}
