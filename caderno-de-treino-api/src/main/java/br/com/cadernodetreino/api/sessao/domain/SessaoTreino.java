package br.com.cadernodetreino.api.sessao.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Um treino realizado (ou em andamento). Raiz do agregado: as séries só são criadas,
 * corrigidas e removidas por aqui, que é onde moram as regras ("não registrar em treino finalizado",
 * "numerar as séries por exercício"...).
 */
@Getter
@Entity
@Table(name = "sessao_treino")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SessaoTreino extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    /** Divisão do plano que originou o treino (null = treino livre, ou o plano foi apagado). */
    @Column(name = "divisao_id")
    private UUID divisaoId;

    /** Cópia do nome da divisão: o histórico continua legível mesmo se o plano mudar. */
    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, updatable = false)
    private Instant inicio;

    private Instant fim;

    /** Percepção de esforço do treino todo, de 1 (leve) a 10 (máximo). */
    @Column(name = "rpe_sessao")
    private Integer rpeSessao;

    @Column(nullable = false)
    private boolean deload;

    @Column(length = 1000)
    private String observacao;

    @OneToMany(mappedBy = "sessao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("concluidaEm")
    private List<SerieExecutada> series = new ArrayList<>();

    private SessaoTreino(UUID id, UUID usuarioId, UUID divisaoId, String nome, boolean deload, Instant inicio) {
        usarIdDoCliente(id);
        this.usuarioId = usuarioId;
        this.divisaoId = divisaoId;
        this.nome = nome;
        this.deload = deload;
        this.inicio = inicio;
    }

    /**
     * "Método fábrica": o nome diz a intenção melhor que um {@code new SessaoTreino(...)}.
     *
     * @param id     id gerado pelo app (treino iniciado offline) ou null para gerar aqui
     * @param inicio quando o treino começou de verdade (offline, pode ser antes do envio)
     */
    public static SessaoTreino iniciar(UUID id, UUID usuarioId, UUID divisaoId, String nome, boolean deload,
                                       Instant inicio) {
        return new SessaoTreino(id, usuarioId, divisaoId, nome, deload, inicio);
    }

    public boolean isEmAndamento() {
        return fim == null;
    }

    /**
     * @param serieId     id gerado pelo app (série registrada offline) ou null para gerar aqui
     * @param concluidaEm quando a série foi feita de verdade
     */
    public SerieExecutada registrarSerie(UUID serieId, UUID exercicioId, UUID exercicioPrescritoId, TipoSerie tipo,
                                         int reps, BigDecimal cargaKg, Integer rir, Integer descansoRealSeg,
                                         Instant concluidaEm) {
        if (!isEmAndamento()) {
            throw new RegraNegocioException("Este treino já foi finalizado.");
        }
        if (concluidaEm.isBefore(inicio)) {
            throw new RegraNegocioException("A série não pode ter sido feita antes do início do treino.");
        }
        // Próximo número = maior número já usado neste exercício + 1. Usar o maior (e não a
        // quantidade) evita repetir número quando uma série do meio foi apagada.
        int numero = series.stream()
                .filter(s -> s.getExercicioId().equals(exercicioId))
                .mapToInt(SerieExecutada::getNumero)
                .max()
                .orElse(0) + 1;
        SerieExecutada serie = new SerieExecutada(serieId, this, exercicioId, exercicioPrescritoId, numero, tipo,
                reps, cargaKg, rir, descansoRealSeg, concluidaEm);
        series.add(serie);
        return serie;
    }

    public boolean possuiSerie(UUID serieId) {
        return series.stream().anyMatch(s -> s.getId().equals(serieId));
    }

    public SerieExecutada serie(UUID serieId) {
        return series.stream()
                .filter(s -> serieId.equals(s.getId()))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Série não encontrada neste treino."));
    }

    public void removerSerie(UUID serieId) {
        series.remove(serie(serieId));   // orphanRemoval: sai da lista → DELETE no banco
    }

    public void finalizar(Instant fim, Integer rpeSessao, String observacao) {
        if (!isEmAndamento()) {
            throw new RegraNegocioException("Este treino já foi finalizado.");
        }
        if (series.isEmpty()) {
            throw new RegraNegocioException("Registre ao menos uma série antes de finalizar, ou descarte o treino.");
        }
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("O fim do treino não pode ser antes do início.");
        }
        this.fim = fim;
        this.rpeSessao = rpeSessao;
        this.observacao = observacao;
    }

    /** Soma de carga × reps das séries válidas (sem aquecimento). */
    public BigDecimal volumeTotalKg() {
        return series.stream().map(SerieExecutada::volumeKg).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long totalSeriesValidas() {
        return series.stream().filter(s -> s.getTipo() != TipoSerie.AQUECIMENTO).count();
    }

    public Set<UUID> exercicioIds() {
        return series.stream().map(SerieExecutada::getExercicioId).collect(Collectors.toSet());
    }

    /** null enquanto o treino está em andamento. */
    public Duration duracao() {
        return fim == null ? null : Duration.between(inicio, fim);
    }

    public List<SerieExecutada> getSeries() {
        return Collections.unmodifiableList(series);
    }
}
