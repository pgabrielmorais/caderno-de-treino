package br.com.cadernodetreino.api.plano.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/** Um exercício dentro de uma divisão, com séries, repetições, carga e descanso planejados. */
@Getter
@Entity
@Table(name = "exercicio_prescrito")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExercicioPrescrito extends EntidadeBase {

    public static final BigDecimal INCREMENTO_PADRAO_KG = new BigDecimal("2.5");

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "divisao_id", nullable = false, updatable = false)
    private DivisaoTreino divisao;

    // Só o id: Exercicio é de outro módulo (fronteira entre módulos, como em RefreshToken.usuarioId)
    @Column(name = "exercicio_id", nullable = false)
    private UUID exercicioId;

    @Column(nullable = false)
    private int ordem;

    @Column(name = "grupo_conjugado")
    private Integer grupoConjugado;

    @Column(nullable = false)
    private int series;

    @Column(name = "reps_min", nullable = false)
    private int repsMin;

    @Column(name = "reps_max", nullable = false)
    private int repsMax;

    // BigDecimal: valor decimal exato (double teria erros como 2.5 + 0.1 = 2.6000000000000005)
    @Column(name = "carga_kg", precision = 6, scale = 2)
    private BigDecimal cargaKg;

    @Column(name = "descanso_seg", nullable = false)
    private int descansoSeg;

    @Column(name = "rir_alvo")
    private Integer rirAlvo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MetodoTreino metodo;

    @Column(name = "incremento_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal incrementoKg;

    @Column(length = 500)
    private String observacao;

    ExercicioPrescrito(DivisaoTreino divisao, UUID id) {
        usarIdDoCliente(id);
        this.divisao = divisao;
    }

    public void aplicar(int ordem, Prescricao p) {
        if (p.repsMax() < p.repsMin()) {
            throw new RegraNegocioException("A repetição máxima não pode ser menor que a mínima.");
        }
        this.ordem = ordem;
        this.exercicioId = p.exercicioId();
        this.series = p.series();
        this.repsMin = p.repsMin();
        this.repsMax = p.repsMax();
        this.cargaKg = p.cargaKg();
        this.descansoSeg = p.descansoSeg();
        this.rirAlvo = p.rirAlvo();
        this.metodo = p.metodo() != null ? p.metodo() : MetodoTreino.NORMAL;
        this.incrementoKg = p.incrementoKg() != null ? p.incrementoKg() : INCREMENTO_PADRAO_KG;
        this.grupoConjugado = p.grupoConjugado();
        this.observacao = p.observacao();
    }
}
