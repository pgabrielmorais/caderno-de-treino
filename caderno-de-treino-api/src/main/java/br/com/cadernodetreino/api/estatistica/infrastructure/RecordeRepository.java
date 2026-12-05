package br.com.cadernodetreino.api.estatistica.infrastructure;

import br.com.cadernodetreino.api.estatistica.domain.RecordePessoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface RecordeRepository extends JpaRepository<RecordePessoal, UUID> {

    /**
     * Melhor valor de cada exercício + tipo. "select new ..." monta o record direto na consulta
     * (GROUP BY + MAX no banco: volta uma linha por combinação, não o histórico inteiro).
     */
    @Query("""
            select new br.com.cadernodetreino.api.estatistica.infrastructure.MelhorMarca(
                       r.exercicioId, r.tipo, max(r.valor))
              from RecordePessoal r
             where r.usuarioId = :usuarioId and r.exercicioId in :exercicioIds
             group by r.exercicioId, r.tipo
            """)
    List<MelhorMarca> melhores(@Param("usuarioId") UUID usuarioId, @Param("exercicioIds") Collection<UUID> exercicioIds);

    List<RecordePessoal> findByUsuarioId(UUID usuarioId);

    List<RecordePessoal> findByUsuarioIdAndSessaoId(UUID usuarioId, UUID sessaoId);
}
