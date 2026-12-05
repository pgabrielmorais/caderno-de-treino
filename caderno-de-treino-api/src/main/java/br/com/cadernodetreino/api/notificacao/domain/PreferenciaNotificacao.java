package br.com.cadernodetreino.api.notificacao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Preferências de aviso de um usuário. A chave primária é o próprio usuario_id (relação 1 para 1).
 * Não estende EntidadeBase: não precisa de id próprio nem de auditoria.
 */
@Getter
@Entity
@Table(name = "preferencia_notificacao")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PreferenciaNotificacao {

    public static final int DIAS_PADRAO = 3;

    @Id
    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "avisar_inatividade", nullable = false)
    private boolean avisarInatividade;

    @Column(name = "dias_inatividade", nullable = false)
    private int diasInatividade;

    @Column(name = "ultimo_aviso_inatividade_em")
    private Instant ultimoAvisoInatividadeEm;

    /** Valores padrão para quem nunca mexeu nas preferências. */
    public static PreferenciaNotificacao padrao(UUID usuarioId) {
        PreferenciaNotificacao p = new PreferenciaNotificacao();
        p.usuarioId = usuarioId;
        p.avisarInatividade = true;
        p.diasInatividade = DIAS_PADRAO;
        return p;
    }

    public void alterar(boolean avisarInatividade, int diasInatividade) {
        this.avisarInatividade = avisarInatividade;
        this.diasInatividade = diasInatividade;
    }

    /**
     * Avisar "você está há X dias sem treinar"? Só uma vez por período de inatividade: se já avisou
     * depois do último treino, não avisa de novo até a pessoa treinar outra vez.
     */
    public boolean deveAvisarInatividade(Instant ultimoTreino, Instant agora) {
        if (!avisarInatividade || ultimoTreino == null) {
            return false;
        }
        boolean parado = Duration.between(ultimoTreino, agora).toDays() >= diasInatividade;
        boolean jaAvisou = ultimoAvisoInatividadeEm != null && ultimoAvisoInatividadeEm.isAfter(ultimoTreino);
        return parado && !jaAvisou;
    }

    public void registrarAvisoInatividade(Instant agora) {
        this.ultimoAvisoInatividadeEm = agora;
    }
}
