package br.com.cadernodetreino.api.exercicio.infrastructure;

import br.com.cadernodetreino.api.exercicio.domain.Equipamento;
import br.com.cadernodetreino.api.exercicio.domain.Exercicio;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscular;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscularAlvo;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Monta a consulta de busca de exercícios com a Criteria API do JPA.
 * <p>
 * Por que não um @Query fixo? Os filtros são opcionais. Com JPQL fixo teríamos condições como
 * "(:grupo IS NULL OR ...)", que o PostgreSQL não otimiza bem e que dão erro de tipo com parâmetros
 * nulos. Aqui cada filtro só entra na consulta (vira um "Predicate", um pedaço do WHERE) se foi
 * informado.
 */
public final class ExercicioSpecs {

    private ExercicioSpecs() {
    }

    public static Specification<Exercicio> busca(UUID usuarioId, GrupoMuscular grupo, Equipamento equipamento,
                                                 String texto, boolean somentePersonalizados) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            filtros.add(cb.isTrue(root.get("ativo")));

            // Visibilidade: só os do próprio usuário, ou (globais OU do usuário)
            if (somentePersonalizados) {
                filtros.add(cb.equal(root.get("usuarioId"), usuarioId));
            } else {
                filtros.add(cb.or(cb.isNull(root.get("usuarioId")), cb.equal(root.get("usuarioId"), usuarioId)));
            }

            if (grupo != null) {
                // JOIN com a tabela de grupos. Como cada exercício tem no máximo uma linha por grupo
                // (chave primária exercicio_id + grupo_muscular), o join não duplica resultados.
                Join<Exercicio, GrupoMuscularAlvo> grupos = root.join("grupos");
                filtros.add(cb.equal(grupos.get("grupoMuscular"), grupo));
            }

            if (equipamento != null) {
                filtros.add(cb.equal(root.get("equipamento"), equipamento));
            }

            if (texto != null && !texto.isBlank()) {
                // WHERE lower(nome) LIKE '%supino%'
                String padrao = "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";
                filtros.add(cb.like(cb.lower(root.get("nome")), padrao));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
