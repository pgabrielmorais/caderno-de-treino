package br.com.cadernodetreino.api.plano.infrastructure;

import br.com.cadernodetreino.api.plano.domain.DivisaoTreino;
import br.com.cadernodetreino.api.plano.domain.PlanoTreino;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlanoRepository extends JpaRepository<PlanoTreino, UUID> {

    /** Plano ativo primeiro, depois os mais recentes. */
    List<PlanoTreino> findByUsuarioIdOrderByAtivoDescCriadoEmDesc(UUID usuarioId);

    /** Busca já filtrando pelo dono: plano de outro usuário simplesmente "não existe". */
    Optional<PlanoTreino> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    Optional<PlanoTreino> findByUsuarioIdAndAtivoTrue(UUID usuarioId);

    boolean existsByUsuarioIdAndAtivoTrue(UUID usuarioId);

    /** Sincronização: planos criados ou alterados a partir de um instante. */
    List<PlanoTreino> findByUsuarioIdAndAtualizadoEmGreaterThanEqual(UUID usuarioId, Instant desde);

    /** Sincronização inicial: todos os planos do usuário. */
    List<PlanoTreino> findByUsuarioId(UUID usuarioId);

    /**
     * Desativa os outros planos do usuário num único UPDATE. Precisa rodar ANTES de ativar o novo:
     * o índice único parcial (um ativo por usuário) não é "deferrable", então os dois ativos não
     * podem coexistir nem por um instante.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update PlanoTreino p
               set p.ativo = false, p.atualizadoEm = :agora, p.versao = p.versao + 1
             where p.usuarioId = :usuarioId and p.ativo = true and p.id <> :exceto
            """)
    int desativarOutros(@Param("usuarioId") UUID usuarioId, @Param("exceto") UUID exceto,
                        @Param("agora") Instant agora);

    /** Uma divisão, desde que o plano dela seja do usuário. Navega pela relação: d.plano.usuarioId. */
    @Query("select d from DivisaoTreino d where d.id = :divisaoId and d.plano.usuarioId = :usuarioId")
    Optional<DivisaoTreino> buscarDivisao(@Param("usuarioId") UUID usuarioId, @Param("divisaoId") UUID divisaoId);
}
