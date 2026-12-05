package br.com.cadernodetreino.api.sessao.infrastructure;

import br.com.cadernodetreino.api.sessao.domain.SessaoTreino;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Só consultas derivadas do nome do método. Repare como o nome descreve o WHERE:
 * findFirstByUsuarioIdAndFimIsNull → WHERE usuario_id = ? AND fim IS NULL LIMIT 1
 */
public interface SessaoRepository extends JpaRepository<SessaoTreino, UUID> {

    Optional<SessaoTreino> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    /** O treino em andamento (só pode existir um). */
    Optional<SessaoTreino> findFirstByUsuarioIdAndFimIsNull(UUID usuarioId);

    boolean existsByUsuarioIdAndFimIsNull(UUID usuarioId);

    /** Histórico: treinos finalizados que começaram no intervalo [de, ate). */
    Page<SessaoTreino> findByUsuarioIdAndFimIsNotNullAndInicioGreaterThanEqualAndInicioLessThan(
            UUID usuarioId, Instant de, Instant ate, Pageable pageable);

    /** Sincronização: treinos criados ou alterados a partir de um instante. */
    List<SessaoTreino> findByUsuarioIdAndAtualizadoEmGreaterThanEqual(UUID usuarioId, Instant desde);

    /** Sincronização inicial: treinos que começaram a partir de um instante. */
    List<SessaoTreino> findByUsuarioIdAndInicioGreaterThanEqual(UUID usuarioId, Instant desde);

    /** Treinos finalizados num período (estatísticas, progressão). */
    List<SessaoTreino> findByUsuarioIdAndFimIsNotNullAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
            UUID usuarioId, Instant de, Instant ate);

    /** Último treino finalizado (lembrete "dias sem treinar"). */
    Optional<SessaoTreino> findFirstByUsuarioIdAndFimIsNotNullOrderByInicioDesc(UUID usuarioId);

    /** Último treino de deload finalizado (para saber quando sugerir o próximo). */
    Optional<SessaoTreino> findFirstByUsuarioIdAndDeloadTrueAndFimIsNotNullOrderByInicioDesc(UUID usuarioId);

    /** Último treino finalizado de uma destas divisões (para saber qual vem a seguir). */
    Optional<SessaoTreino> findFirstByUsuarioIdAndFimIsNotNullAndDivisaoIdInOrderByInicioDesc(
            UUID usuarioId, Collection<UUID> divisaoIds);
}
