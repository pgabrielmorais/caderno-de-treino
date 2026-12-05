package br.com.cadernodetreino.api.progressao.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/** A sugestão vigente para um exercício do plano. Existe no máximo uma por exercício prescrito. */
@Getter
@Entity
@Table(name = "sugestao_carga")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SugestaoCarga extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "exercicio_prescrito_id", nullable = false, updatable = false)
    private UUID exercicioPrescritoId;

    @Column(name = "sessao_origem_id")
    private UUID sessaoOrigemId;

    @Column(name = "carga_kg", nullable = false, precision = 6, scale = 2)
    private BigDecimal cargaKg;

    @Column(name = "reps_alvo", nullable = false)
    private int repsAlvo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AcaoProgressao acao;

    @Column(nullable = false)
    private String motivo;

    @Column(name = "falhas_consecutivas", nullable = false)
    private int falhasConsecutivas;

    public SugestaoCarga(UUID usuarioId, UUID exercicioPrescritoId) {
        this.usuarioId = usuarioId;
        this.exercicioPrescritoId = exercicioPrescritoId;
    }

    public void aplicar(Recomendacao r, UUID sessaoOrigemId) {
        this.acao = r.acao();
        this.cargaKg = r.cargaKg();
        this.repsAlvo = r.repsAlvo();
        this.motivo = r.motivo();
        this.falhasConsecutivas = r.falhasConsecutivas();
        this.sessaoOrigemId = sessaoOrigemId;
    }

    /** Ficou abaixo da meta no último treino (conta para o gatilho de deload por estagnação). */
    public boolean isEstagnada() {
        return falhasConsecutivas > 0 || acao == AcaoProgressao.REDUZIR;
    }
}
