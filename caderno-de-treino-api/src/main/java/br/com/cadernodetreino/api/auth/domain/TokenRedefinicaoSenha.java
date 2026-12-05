package br.com.cadernodetreino.api.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Link de uso único para redefinir a senha. Registro imutável (só muda usado_em), por isso não
 * estende EntidadeBase: não precisa de versão nem de atualizado_em.
 */
@Getter
@Entity
@Table(name = "token_redefinicao_senha")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TokenRedefinicaoSenha {

    @Id
    private UUID id = UUID.randomUUID();

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "token_hash", nullable = false, length = 64, updatable = false)
    private String tokenHash;

    @Column(name = "expira_em", nullable = false, updatable = false)
    private Instant expiraEm;

    @Column(name = "usado_em")
    private Instant usadoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    public TokenRedefinicaoSenha(UUID usuarioId, String tokenHash, Instant agora, Instant expiraEm) {
        this.usuarioId = usuarioId;
        this.tokenHash = tokenHash;
        this.criadoEm = agora;
        this.expiraEm = expiraEm;
    }

    public boolean isValido(Instant agora) {
        return usadoEm == null && agora.isBefore(expiraEm);
    }

    public void usar(Instant agora) {
        this.usadoEm = agora;
    }
}
