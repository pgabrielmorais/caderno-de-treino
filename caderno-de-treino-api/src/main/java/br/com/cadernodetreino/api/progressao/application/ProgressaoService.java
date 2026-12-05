package br.com.cadernodetreino.api.progressao.application;

import br.com.cadernodetreino.api.plano.application.PlanoService;
import br.com.cadernodetreino.api.plano.dto.DivisaoResponse;
import br.com.cadernodetreino.api.plano.dto.PlanoResponse;
import br.com.cadernodetreino.api.plano.dto.PrescricaoResponse;
import br.com.cadernodetreino.api.progressao.domain.CalculadoraProgressao;
import br.com.cadernodetreino.api.progressao.domain.ConselheiroDeload;
import br.com.cadernodetreino.api.progressao.domain.MetaPrescrita;
import br.com.cadernodetreino.api.progressao.domain.SerieRealizada;
import br.com.cadernodetreino.api.progressao.domain.SugestaoCarga;
import br.com.cadernodetreino.api.progressao.dto.SugestaoCargaResponse;
import br.com.cadernodetreino.api.progressao.infrastructure.SugestaoCargaRepository;
import br.com.cadernodetreino.api.sessao.application.SessaoService;
import br.com.cadernodetreino.api.sessao.domain.SessaoFinalizadaEvent;
import br.com.cadernodetreino.api.sessao.domain.TipoSerie;
import br.com.cadernodetreino.api.sessao.dto.SerieResponse;
import br.com.cadernodetreino.api.sessao.dto.SessaoResponse;
import br.com.cadernodetreino.api.sessao.dto.UltimaExecucaoResponse;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Sugestão de carga e de deload.
 * <p>
 * Reage ao {@link SessaoFinalizadaEvent}: o módulo sessao publica o evento sem saber que este módulo
 * existe (padrão Observer). As regras de cálculo moram em classes puras do domínio
 * ({@link CalculadoraProgressao}, {@link ConselheiroDeload}); aqui só se juntam os dados.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressaoService {

    private final SugestaoCargaRepository repository;
    private final PlanoService planoService;
    private final SessaoService sessaoService;
    private final Clock clock;

    /**
     * Roda DEPOIS do commit do treino (AFTER_COMMIT), numa transação nova (REQUIRES_NEW): a do treino já
     * terminou. Se algo der errado aqui, o treino continua salvo; só a sugestão não é atualizada.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoFinalizarSessao(SessaoFinalizadaEvent evento) {
        try {
            atualizarSugestoes(evento.usuarioId(), evento.sessaoId());
        } catch (RuntimeException e) {
            log.warn("Não foi possível atualizar as sugestões de carga da sessão {}", evento.sessaoId(), e);
        }
    }

    void atualizarSugestoes(UUID usuarioId, UUID sessaoId) {
        SessaoResponse sessao = sessaoService.buscar(usuarioId, sessaoId);
        if (sessao.divisaoId() == null || sessao.deload()) {
            return;   // treino livre não tem meta; deload é carga reduzida de propósito
        }
        DivisaoResponse divisao;
        try {
            divisao = planoService.buscarDivisao(usuarioId, sessao.divisaoId());
        } catch (RecursoNaoEncontradoException e) {
            return;   // o plano foi apagado depois do treino
        }
        for (PrescricaoResponse p : divisao.exercicios()) {
            List<SerieRealizada> feitas = sessao.series().stream()
                    .filter(s -> s.tipo() != TipoSerie.AQUECIMENTO)
                    .filter(s -> p.id().equals(s.exercicioPrescritoId())
                            || (s.exercicioPrescritoId() == null && p.exercicioId().equals(s.exercicioId())))
                    .map(s -> new SerieRealizada(s.reps(), s.cargaKg()))
                    .toList();
            SugestaoCarga sugestao = repository.findByExercicioPrescritoId(p.id())
                    .orElseGet(() -> new SugestaoCarga(usuarioId, p.id()));
            CalculadoraProgressao.calcular(meta(p), feitas, sugestao.getFalhasConsecutivas())
                    .ifPresent(r -> {
                        sugestao.aplicar(r, sessaoId);
                        repository.save(sugestao);
                    });
        }
    }

    /** Sugestão para cada exercício da divisão, na ordem do treino. */
    @Transactional(readOnly = true)
    public List<SugestaoCargaResponse> sugestoes(UUID usuarioId, DivisaoResponse divisao) {
        Map<UUID, SugestaoCarga> salvas = repository
                .findByUsuarioIdAndExercicioPrescritoIdIn(usuarioId,
                        divisao.exercicios().stream().map(PrescricaoResponse::id).toList())
                .stream()
                .collect(Collectors.toMap(SugestaoCarga::getExercicioPrescritoId, Function.identity()));
        return divisao.exercicios().stream()
                .sorted(Comparator.comparingInt(PrescricaoResponse::ordem))
                .map(p -> {
                    SugestaoCarga s = salvas.get(p.id());
                    return s != null
                            ? new SugestaoCargaResponse(p.id(), p.exercicioId(), p.exercicioNome(), p.series(),
                                    s.getCargaKg(), s.getRepsAlvo(), s.getAcao(), s.getMotivo())
                            : semHistorico(usuarioId, p);
                })
                .toList();
    }

    /** Motivo para recomendar deload, ou null se não for a hora. */
    @Transactional(readOnly = true)
    public String avaliarDeload(UUID usuarioId, PlanoResponse plano) {
        Instant referencia = sessaoService.ultimoDeload(usuarioId)
                .orElseGet(() -> plano.dataInicio() != null
                        ? plano.dataInicio().atStartOfDay(ZoneOffset.UTC).toInstant()
                        : plano.criadoEm());
        List<UUID> prescritos = plano.divisoes().stream()
                .flatMap(d -> d.exercicios().stream())
                .map(PrescricaoResponse::id)
                .toList();
        long estagnados = repository.findByUsuarioIdAndExercicioPrescritoIdIn(usuarioId, prescritos).stream()
                .filter(SugestaoCarga::isEstagnada)
                .count();
        return ConselheiroDeload.avaliar(plano.semanasAteDeload(), referencia, clock.instant(), estagnados)
                .orElse(null);
    }

    /** Ainda não há sugestão calculada: usa a carga do plano ou a do último treino com o exercício. */
    private SugestaoCargaResponse semHistorico(UUID usuarioId, PrescricaoResponse p) {
        if (p.cargaKg() != null) {
            return new SugestaoCargaResponse(p.id(), p.exercicioId(), p.exercicioNome(), p.series(), p.cargaKg(),
                    p.repsMin(), null, "Carga definida no plano.");
        }
        BigDecimal ultimaCarga = sessaoService.ultimaExecucao(usuarioId, p.exercicioId())
                .map(UltimaExecucaoResponse::series)
                .flatMap(series -> series.stream()
                        .filter(s -> s.tipo() != TipoSerie.AQUECIMENTO)
                        .map(SerieResponse::cargaKg)
                        .filter(Objects::nonNull)
                        .max(Comparator.naturalOrder()))
                .orElse(null);
        if (ultimaCarga != null) {
            return new SugestaoCargaResponse(p.id(), p.exercicioId(), p.exercicioNome(), p.series(), ultimaCarga,
                    p.repsMin(), null, "Mesma carga da última vez que você fez este exercício.");
        }
        return new SugestaoCargaResponse(p.id(), p.exercicioId(), p.exercicioNome(), p.series(), null, p.repsMin(),
                null, "Primeira vez: escolha uma carga que permita " + p.repsMin() + " a " + p.repsMax()
                        + " reps com boa execução.");
    }

    private static MetaPrescrita meta(PrescricaoResponse p) {
        return new MetaPrescrita(p.series(), p.repsMin(), p.repsMax(), p.incrementoKg());
    }
}
