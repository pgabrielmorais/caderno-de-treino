package br.com.cadernodetreino.api.auth.infrastructure;

import br.com.cadernodetreino.api.auth.domain.TokenRedefinicaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TokenRedefinicaoRepository extends JpaRepository<TokenRedefinicaoSenha, UUID> {

    Optional<TokenRedefinicaoSenha> findByTokenHash(String tokenHash);

    /** Ao pedir um link novo ou redefinir a senha, os links anteriores deixam de valer. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update TokenRedefinicaoSenha t set t.usadoEm = :agora
             where t.usuarioId = :usuarioId and t.usadoEm is null
            """)
    int invalidarPendentes(@Param("usuarioId") UUID usuarioId, @Param("agora") Instant agora);
}
