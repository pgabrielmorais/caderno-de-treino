package br.com.cadernodetreino.api.sessao.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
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
import java.time.Instant;
import java.util.UUID;

/** Uma série feita de verdade: "10 repetições com 40 kg, sobrando 2 no tanque (RIR 2)". */
@Getter
@Entity
@Table(name = "serie_executada")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SerieExecutada extends EntidadeBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sessao_id", nullable = false, updatable = false)
    private SessaoTreino sessao;

    @Column(name = "exercicio_id", nullable = false, updatable = false)
    private UUID exercicioId;

    /** De qual linha do plano esta série veio (null = exercício extra, fora do plano). */
    @Column(name = "exercicio_prescrito_id", updatable = false)
    private UUID exercicioPrescritoId;

    /** 1ª, 2ª, 3ª série DESTE exercício nesta sessão. */
    @Column(nullable = false, updatable = false)
    private int numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TipoSerie tipo;

    @Column(nullable = false)
    private int reps;

    @Column(name = "carga_kg", nullable = false, precision = 6, scale = 2)
    private BigDecimal cargaKg;

    /** Reps In Reserve: quantas repetições ainda daria para fazer (0 = falha). */
    private Integer rir;

    @Column(name = "descanso_real_seg")
    private Integer descansoRealSeg;

    @Column(name = "concluida_em", nullable = false, updatable = false)
    private Instant concluidaEm;

    SerieExecutada(UUID id, SessaoTreino sessao, UUID exercicioId, UUID exercicioPrescritoId, int numero,
                   TipoSerie tipo, int reps, BigDecimal cargaKg, Integer rir, Integer descansoRealSeg,
                   Instant concluidaEm) {
        usarIdDoCliente(id);
        this.sessao = sessao;
        this.exercicioId = exercicioId;
        this.exercicioPrescritoId = exercicioPrescritoId;
        this.numero = numero;
        this.concluidaEm = concluidaEm;
        corrigir(tipo, reps, cargaKg, rir, descansoRealSeg);
    }

    /** Corrige um registro errado (ex.: digitou 400 kg em vez de 40). */
    public void corrigir(TipoSerie tipo, int reps, BigDecimal cargaKg, Integer rir, Integer descansoRealSeg) {
        this.tipo = tipo;
        this.reps = reps;
        this.cargaKg = cargaKg;
        this.rir = rir;
        this.descansoRealSeg = descansoRealSeg;
    }

    /** Volume = carga × repetições. Aquecimento não conta. */
    public BigDecimal volumeKg() {
        if (tipo == TipoSerie.AQUECIMENTO) {
            return BigDecimal.ZERO;
        }
        return cargaKg.multiply(BigDecimal.valueOf(reps));
    }
}
