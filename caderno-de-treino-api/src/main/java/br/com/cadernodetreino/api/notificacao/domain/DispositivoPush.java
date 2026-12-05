package br.com.cadernodetreino.api.notificacao.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Um aparelho (ou navegador) que recebe notificações. O token vem do Firebase no app. */
@Getter
@Entity
@Table(name = "dispositivo_push")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DispositivoPush extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(nullable = false, length = 512, updatable = false)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Plataforma plataforma;

    @Column(name = "ultimo_uso_em", nullable = false)
    private Instant ultimoUsoEm;

    public DispositivoPush(UUID usuarioId, String token, Plataforma plataforma, Instant agora) {
        this.token = token;
        vincular(usuarioId, plataforma, agora);
    }

    /** O mesmo aparelho pode trocar de conta (logout + login de outra pessoa). */
    public void vincular(UUID usuarioId, Plataforma plataforma, Instant agora) {
        this.usuarioId = usuarioId;
        this.plataforma = plataforma;
        this.ultimoUsoEm = agora;
    }
}
