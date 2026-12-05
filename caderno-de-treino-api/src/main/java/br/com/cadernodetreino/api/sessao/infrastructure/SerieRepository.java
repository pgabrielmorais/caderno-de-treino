package br.com.cadernodetreino.api.sessao.infrastructure;

import br.com.cadernodetreino.api.sessao.domain.SerieExecutada;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SerieRepository extends JpaRepository<SerieExecutada, UUID> {

    /**
     * Ids das sessões FINALIZADAS mais recentes em que o usuário fez este exercício.
     * {@code Limit} (Spring Data 3.2+) vira um LIMIT no SQL: Limit.of(1) = só a última.
     * "s.sessao.usuarioId" navega pela relação: o Hibernate gera o JOIN com sessao_treino sozinho.
     */
    @Query("""
            select s.sessao.id from SerieExecutada s
             where s.sessao.usuarioId = :usuarioId
               and s.exercicioId = :exercicioId
               and s.sessao.fim is not null
             order by s.sessao.inicio desc
            """)
    List<UUID> sessoesComExercicio(@Param("usuarioId") UUID usuarioId, @Param("exercicioId") UUID exercicioId,
                                   Limit limite);

    List<SerieExecutada> findBySessaoIdAndExercicioIdOrderByNumero(UUID sessaoId, UUID exercicioId);
}
