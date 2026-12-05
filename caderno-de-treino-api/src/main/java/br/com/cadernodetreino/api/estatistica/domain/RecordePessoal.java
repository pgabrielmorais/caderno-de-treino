package br.com.cadernodetreino.api.estatistica.domain;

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
import java.time.Instant;
import java.util.UUID;

/** Um recorde batido. O histórico fica guardado: o recorde ATUAL é o de maior valor. */
@Getter
@Entity
@Table(name = "recorde_pessoal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecordePessoal extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "exercicio_id", nullable = false, updatable = false)
    private UUID exercicioId;

    @Column(name = "sessao_id", nullable = false, updatable = false)
    private UUID sessaoId;

    @Column(name = "serie_id")
    private UUID serieId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRecorde tipo;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal valor;

    @Column(name = "alcancado_em", nullable = false)
    private Instant alcancadoEm;

    public RecordePessoal(UUID usuarioId, UUID sessaoId, NovoRecorde r) {
        this.usuarioId = usuarioId;
        this.sessaoId = sessaoId;
        this.exercicioId = r.exercicioId();
        this.serieId = r.serieId();
        this.tipo = r.tipo();
        this.valor = r.valor();
        this.alcancadoEm = r.alcancadoEm();
    }
}
