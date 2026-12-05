package br.com.cadernodetreino.api.plano.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Raiz do agregado "plano": PlanoTreino → DivisaoTreino → ExercicioPrescrito.
 * <p>
 * Agregado = grupo de objetos que muda junto. De fora, só se altera o plano pelos métodos dele;
 * as divisões e prescrições são criadas e removidas por aqui. Com {@code cascade = ALL} e
 * {@code orphanRemoval = true}, salvar o plano salva tudo, e tirar uma divisão da lista apaga a
 * linha no banco.
 */
@Getter
@Entity
@Table(name = "plano_treino")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanoTreino extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ObjetivoTreino objetivo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "semanas_ate_deload")
    private Integer semanasAteDeload;

    // mappedBy = "plano": quem guarda a chave estrangeira (plano_id) é o lado DivisaoTreino.plano
    @OneToMany(mappedBy = "plano", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem")
    private List<DivisaoTreino> divisoes = new ArrayList<>();

    /** @param id id gerado pelo cliente (app offline) ou null para gerar aqui */
    public PlanoTreino(UUID id, UUID usuarioId) {
        usarIdDoCliente(id);
        this.usuarioId = usuarioId;
    }

    public void atualizarDados(String nome, ObjetivoTreino objetivo, String descricao,
                               LocalDate dataInicio, LocalDate dataFim, Integer semanasAteDeload) {
        if (dataInicio != null && dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new RegraNegocioException("A data de fim não pode ser anterior à data de início.");
        }
        this.nome = nome.trim();
        this.objetivo = objetivo;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.semanasAteDeload = semanasAteDeload;
    }

    public void ativar() {
        this.ativo = true;
    }

    public DivisaoTreino novaDivisao(UUID id) {
        DivisaoTreino divisao = new DivisaoTreino(this, id);
        divisoes.add(divisao);
        return divisao;
    }

    public Optional<DivisaoTreino> divisao(UUID id) {
        return divisoes.stream().filter(d -> id.equals(d.getId())).findFirst();
    }

    /** Remove as divisões que não estão em {@code idsMantidos}. */
    public void manterSomenteDivisoes(Set<UUID> idsMantidos) {
        divisoes.removeIf(d -> !idsMantidos.contains(d.getId()));
    }

    /** Todos os exercícios usados no plano (para buscar os nomes de uma vez só). */
    public Set<UUID> exercicioIds() {
        return divisoes.stream()
                .flatMap(d -> d.getExercicios().stream())
                .map(ExercicioPrescrito::getExercicioId)
                .collect(Collectors.toSet());
    }

    public List<DivisaoTreino> getDivisoes() {
        return Collections.unmodifiableList(divisoes);
    }
}
