package br.com.cadernodetreino.api.corpo.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Peso, % de gordura e circunferências de um dia. */
@Getter
@Entity
@Table(name = "medida_corporal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MedidaCorporal extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "peso_kg", precision = 5, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "gordura_pct", precision = 4, scale = 1)
    private BigDecimal gorduraPct;

    @Column(name = "cintura_cm", precision = 5, scale = 1)
    private BigDecimal cinturaCm;

    @Column(name = "quadril_cm", precision = 5, scale = 1)
    private BigDecimal quadrilCm;

    @Column(name = "peito_cm", precision = 5, scale = 1)
    private BigDecimal peitoCm;

    @Column(name = "braco_cm", precision = 5, scale = 1)
    private BigDecimal bracoCm;

    @Column(name = "coxa_cm", precision = 5, scale = 1)
    private BigDecimal coxaCm;

    @Column(name = "panturrilha_cm", precision = 5, scale = 1)
    private BigDecimal panturrilhaCm;

    @Column(length = 500)
    private String observacao;

    public MedidaCorporal(UUID id, UUID usuarioId, LocalDate data) {
        usarIdDoCliente(id);
        this.usuarioId = usuarioId;
        this.data = data;
    }

    public void registrar(LocalDate data, Medidas m) {
        if (m.vazia()) {
            throw new RegraNegocioException("Informe ao menos o peso, o % de gordura ou uma medida.");
        }
        this.data = data;
        this.pesoKg = m.pesoKg();
        this.gorduraPct = m.gorduraPct();
        this.cinturaCm = m.cinturaCm();
        this.quadrilCm = m.quadrilCm();
        this.peitoCm = m.peitoCm();
        this.bracoCm = m.bracoCm();
        this.coxaCm = m.coxaCm();
        this.panturrilhaCm = m.panturrilhaCm();
        this.observacao = m.observacao();
    }
}
