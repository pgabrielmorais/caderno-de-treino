package br.com.cadernodetreino.api.plano.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Uma divisão do plano, ex.: "A - Peito e tríceps". */
@Getter
@Entity
@Table(name = "divisao_treino")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DivisaoTreino extends EntidadeBase {

    // LAZY: não carrega o plano inteiro só por ter carregado uma divisão
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_id", nullable = false, updatable = false)
    private PlanoTreino plano;

    @Column(nullable = false, length = 60)
    private String nome;

    @Column(nullable = false)
    private int ordem;

    @Convert(converter = DiasSemanaConverter.class)
    @Column(name = "dias_semana", nullable = false, length = 13)
    private Set<DayOfWeek> diasSemana = EnumSet.noneOf(DayOfWeek.class);

    @OneToMany(mappedBy = "divisao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem")
    private List<ExercicioPrescrito> exercicios = new ArrayList<>();

    /** Só o PlanoTreino cria divisões (construtor visível apenas no pacote). */
    DivisaoTreino(PlanoTreino plano, UUID id) {
        usarIdDoCliente(id);
        this.plano = plano;
    }

    public void atualizar(String nome, int ordem, Collection<DayOfWeek> dias) {
        this.nome = nome.trim();
        this.ordem = ordem;
        // Sempre um Set NOVO: com AttributeConverter, o Hibernate detecta a mudança comparando
        // valores; trocar a referência deixa isso garantido.
        this.diasSemana = dias == null || dias.isEmpty() ? EnumSet.noneOf(DayOfWeek.class) : EnumSet.copyOf(dias);
    }

    public ExercicioPrescrito novoExercicio(UUID id) {
        ExercicioPrescrito prescrito = new ExercicioPrescrito(this, id);
        exercicios.add(prescrito);
        return prescrito;
    }

    public Optional<ExercicioPrescrito> exercicio(UUID id) {
        return exercicios.stream().filter(e -> id.equals(e.getId())).findFirst();
    }

    public void manterSomenteExercicios(Set<UUID> idsMantidos) {
        exercicios.removeIf(e -> !idsMantidos.contains(e.getId()));
    }

    public Set<DayOfWeek> getDiasSemana() {
        return Collections.unmodifiableSet(diasSemana);
    }

    public List<ExercicioPrescrito> getExercicios() {
        return Collections.unmodifiableList(exercicios);
    }
}
