package br.com.cadernodetreino.api.exercicio.infrastructure;

import br.com.cadernodetreino.api.exercicio.domain.Exercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * JpaSpecificationExecutor acrescenta findAll(Specification, Pageable): consultas montadas em tempo de
 * execução, com só os filtros que o usuário mandou (veja ExercicioSpecs).
 */
public interface ExercicioRepository extends JpaRepository<Exercicio, UUID>, JpaSpecificationExecutor<Exercicio> {

    /** Já existe no catálogo global um exercício ativo com este nome? */
    boolean existsByUsuarioIdIsNullAndAtivoTrueAndNomeIgnoreCase(String nome);

    /** O usuário já tem um exercício ativo com este nome? */
    boolean existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCase(UUID usuarioId, String nome);

    /** Idem, ignorando o próprio exercício (usado na edição). */
    boolean existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCaseAndIdNot(UUID usuarioId, String nome, UUID id);

    /** Sincronização: catálogo global + exercícios do usuário alterados a partir de um instante. */
    @Query("""
            select e from Exercicio e
             where (e.usuarioId is null or e.usuarioId = :usuarioId)
               and e.atualizadoEm >= :desde
            """)
    List<Exercicio> visiveisAlteradosDesde(@Param("usuarioId") UUID usuarioId, @Param("desde") Instant desde);
}
