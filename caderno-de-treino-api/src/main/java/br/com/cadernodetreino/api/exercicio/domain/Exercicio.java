package br.com.cadernodetreino.api.exercicio.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Entity
@Table(name = "exercicio")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Exercicio extends EntidadeBase {

    /** NULL = exercício do catálogo global; preenchido = criado por este usuário. */
    @Column(name = "usuario_id", updatable = false)
    private UUID usuarioId;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Equipamento equipamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoExercicio tipo;

    @Column(length = 2000)
    private String instrucoes;

    @Column(nullable = false)
    private boolean ativo;

    /*
     * @ElementCollection: coleção de objetos de valor guardada numa tabela auxiliar.
     * EAGER: os grupos são carregados junto com o exercício, porque toda tela que mostra um
     * exercício mostra os músculos (são no máximo ~5 linhas). Com o default_batch_fetch_size do
     * application.properties, listar 20 exercícios gera 2 consultas, não 21.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "exercicio_grupo_muscular", joinColumns = @JoinColumn(name = "exercicio_id"))
    private Set<GrupoMuscularAlvo> grupos = new HashSet<>();

    private Exercicio(UUID usuarioId) {
        this.usuarioId = usuarioId;
        this.ativo = true;
    }

    /** Único jeito de criar pela API: exercícios globais só entram por migration (seed). */
    public static Exercicio personalizado(UUID usuarioId, String nome, Equipamento equipamento, TipoExercicio tipo,
                                          String instrucoes, Collection<GrupoMuscularAlvo> grupos) {
        return personalizado(null, usuarioId, nome, equipamento, tipo, instrucoes, grupos);
    }

    /** @param id id gerado pelo app (criação offline) ou null para gerar aqui */
    public static Exercicio personalizado(UUID id, UUID usuarioId, String nome, Equipamento equipamento,
                                          TipoExercicio tipo, String instrucoes, Collection<GrupoMuscularAlvo> grupos) {
        Exercicio exercicio = new Exercicio(Objects.requireNonNull(usuarioId));
        exercicio.usarIdDoCliente(id);
        exercicio.atualizar(nome, equipamento, tipo, instrucoes, grupos);
        return exercicio;
    }

    public void atualizar(String nome, Equipamento equipamento, TipoExercicio tipo, String instrucoes,
                          Collection<GrupoMuscularAlvo> grupos) {
        validarGrupos(grupos);
        this.nome = nome.trim();
        this.equipamento = equipamento;
        this.tipo = tipo;
        this.instrucoes = instrucoes;
        // Altera o conteúdo do Set em vez de trocar a referência: o Hibernate acompanha a coleção original.
        this.grupos.clear();
        this.grupos.addAll(grupos);
    }

    /** Exclusão lógica: exercícios já usados em séries continuam no banco para o histórico. */
    public void desativar() {
        this.ativo = false;
    }

    public boolean isGlobal() {
        return usuarioId == null;
    }

    /** Global ou do próprio usuário. */
    public boolean visivelPara(UUID usuarioId) {
        return isGlobal() || this.usuarioId.equals(usuarioId);
    }

    public boolean pertenceA(UUID usuarioId) {
        return !isGlobal() && this.usuarioId.equals(usuarioId);
    }

    public Set<GrupoMuscularAlvo> getGrupos() {
        return Collections.unmodifiableSet(grupos);
    }

    private static void validarGrupos(Collection<GrupoMuscularAlvo> grupos) {
        if (grupos == null || grupos.stream().noneMatch(GrupoMuscularAlvo::isPrincipal)) {
            throw new RegraNegocioException("Informe ao menos um grupo muscular principal.");
        }
        Set<GrupoMuscular> distintos = grupos.stream().map(GrupoMuscularAlvo::getGrupoMuscular).collect(Collectors.toSet());
        if (distintos.size() != grupos.size()) {
            throw new RegraNegocioException("Cada grupo muscular pode aparecer só uma vez.");
        }
    }
}
