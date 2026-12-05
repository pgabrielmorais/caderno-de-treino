package br.com.cadernodetreino.api.sessao.application;

import br.com.cadernodetreino.api.exercicio.application.ExercicioService;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioResumo;
import br.com.cadernodetreino.api.plano.application.PlanoService;
import br.com.cadernodetreino.api.plano.dto.DivisaoResponse;
import br.com.cadernodetreino.api.plano.dto.PrescricaoResponse;
import br.com.cadernodetreino.api.sessao.domain.SerieExecutada;
import br.com.cadernodetreino.api.sessao.domain.SessaoExcluidaEvent;
import br.com.cadernodetreino.api.sessao.domain.SessaoFinalizadaEvent;
import br.com.cadernodetreino.api.sessao.domain.SessaoTreino;
import br.com.cadernodetreino.api.sessao.dto.CorrecaoSerieRequest;
import br.com.cadernodetreino.api.sessao.dto.FinalizarSessaoRequest;
import br.com.cadernodetreino.api.sessao.dto.IniciarSessaoRequest;
import br.com.cadernodetreino.api.sessao.dto.SerieRequest;
import br.com.cadernodetreino.api.sessao.dto.SerieResponse;
import br.com.cadernodetreino.api.sessao.dto.SessaoResponse;
import br.com.cadernodetreino.api.sessao.dto.SessaoResumoResponse;
import br.com.cadernodetreino.api.sessao.dto.UltimaExecucaoResponse;
import br.com.cadernodetreino.api.sessao.infrastructure.SerieRepository;
import br.com.cadernodetreino.api.sessao.infrastructure.SessaoRepository;
import br.com.cadernodetreino.api.shared.common.PaginaResponse;
import br.com.cadernodetreino.api.shared.exception.ConflitoException;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Casos de uso do treino na academia: iniciar, registrar séries, corrigir, finalizar, consultar.
 * <p>
 * Conversa com os outros módulos só pelos services públicos deles:
 * {@link PlanoService#buscarDivisao} e {@link ExercicioService#validarUtilizaveis}/{@link ExercicioService#resumos}.
 * <p>
 * <b>Pensado para o app offline:</b> o app pode mandar o id e o horário de cada coisa (iniciar,
 * série, finalizar) e reenviar tudo quando a internet voltar. Por isso os comandos são
 * <i>idempotentes</i>: repetir o mesmo pedido não cria nada duplicado, só devolve o estado atual.
 */
@Service
@RequiredArgsConstructor
public class SessaoService {

    private static final String NOME_TREINO_LIVRE = "Treino livre";
    /** Tolerância para relógio de celular adiantado. */
    private static final Duration TOLERANCIA_RELOGIO = Duration.ofMinutes(5);
    /** Na primeira sincronização, o app recebe só os treinos deste período. */
    private static final Duration HISTORICO_SINCRONIZACAO_INICIAL = Duration.ofDays(90);

    private final SessaoRepository sessaoRepository;
    private final SerieRepository serieRepository;
    private final PlanoService planoService;
    private final ExercicioService exercicioService;
    private final ApplicationEventPublisher eventos;
    private final Clock clock;

    // ------------------------------------------------------------------ ciclo de vida do treino

    @Transactional
    public SessaoResponse iniciar(UUID usuarioId, IniciarSessaoRequest request) {
        // Idempotência: o mesmo id enviado de novo devolve o treino que já existe
        if (request.id() != null) {
            Optional<SessaoTreino> existente = sessaoRepository.findById(request.id());
            if (existente.isPresent()) {
                return paraResponse(doUsuario(existente.get(), usuarioId));
            }
        }
        if (sessaoRepository.existsByUsuarioIdAndFimIsNull(usuarioId)) {
            throw new ConflitoException("Já existe um treino em andamento. Finalize ou descarte antes de iniciar outro.");
        }
        String nome = request.nome();
        if (request.divisaoId() != null) {
            // 404 se a divisão não existe ou é de outro usuário
            DivisaoResponse divisao = planoService.buscarDivisao(usuarioId, request.divisaoId());
            if (nome == null || nome.isBlank()) {
                nome = divisao.nome();
            }
        }
        if (nome == null || nome.isBlank()) {
            nome = NOME_TREINO_LIVRE;
        }
        SessaoTreino sessao = SessaoTreino.iniciar(request.id(), usuarioId, request.divisaoId(), nome.strip(),
                request.deload(), instanteDoCliente(request.inicio()));
        return paraResponse(sessaoRepository.saveAndFlush(sessao));
    }

    @Transactional
    public SessaoResponse finalizar(UUID usuarioId, UUID sessaoId, FinalizarSessaoRequest request) {
        SessaoTreino sessao = carregar(usuarioId, sessaoId);
        if (!sessao.isEmAndamento()) {
            return paraResponse(sessao);   // idempotente: finalizar de novo só devolve o resultado
        }
        sessao.finalizar(instanteDoCliente(request.fim()), request.rpeSessao(), request.observacao());
        sessaoRepository.flush();
        // Quem escutar este evento com @TransactionalEventListener só recebe depois do COMMIT
        eventos.publishEvent(new SessaoFinalizadaEvent(sessao.getId(), usuarioId, sessao.getDivisaoId(),
                sessao.getInicio(), sessao.getFim()));
        return paraResponse(sessao);
    }

    /** Apaga um treino (finalizado ou não). Para um treino em andamento, é o "descartar". */
    @Transactional
    public void excluir(UUID usuarioId, UUID sessaoId) {
        sessaoRepository.delete(carregar(usuarioId, sessaoId));   // séries vão junto (cascade)
        eventos.publishEvent(new SessaoExcluidaEvent(sessaoId, usuarioId, clock.instant()));
    }

    // ------------------------------------------------------------------ séries

    @Transactional
    public SessaoResponse registrarSerie(UUID usuarioId, UUID sessaoId, SerieRequest request) {
        SessaoTreino sessao = carregar(usuarioId, sessaoId);
        if (request.id() != null) {
            if (sessao.possuiSerie(request.id())) {
                return paraResponse(sessao);   // reenvio da mesma série: nada a fazer
            }
            if (serieRepository.existsById(request.id())) {
                throw new ConflitoException("Este id de série já está em uso.");
            }
        }
        exercicioService.validarUtilizaveis(usuarioId, List.of(request.exercicioId()));
        if (request.exercicioPrescritoId() != null) {
            validarPrescricao(usuarioId, sessao, request.exercicioPrescritoId());
        }
        sessao.registrarSerie(request.id(), request.exercicioId(), request.exercicioPrescritoId(),
                request.tipoOuPadrao(), request.reps(), request.cargaKg(), request.rir(), request.descansoRealSeg(),
                instanteDoCliente(request.concluidaEm()));
        sessao.registrarAlteracao(clock.instant());
        sessaoRepository.flush();
        return paraResponse(sessao);
    }

    @Transactional
    public SessaoResponse corrigirSerie(UUID usuarioId, UUID sessaoId, UUID serieId, CorrecaoSerieRequest request) {
        SessaoTreino sessao = carregar(usuarioId, sessaoId);
        // Corrigir é permitido mesmo depois de finalizar: errar a digitação acontece
        sessao.serie(serieId).corrigir(request.tipoOuPadrao(), request.reps(), request.cargaKg(), request.rir(),
                request.descansoRealSeg());
        sessao.registrarAlteracao(clock.instant());
        return paraResponse(sessao);
    }

    @Transactional
    public SessaoResponse removerSerie(UUID usuarioId, UUID sessaoId, UUID serieId) {
        SessaoTreino sessao = carregar(usuarioId, sessaoId);
        sessao.removerSerie(serieId);
        sessao.registrarAlteracao(clock.instant());
        return paraResponse(sessao);
    }

    // ------------------------------------------------------------------ consultas

    @Transactional(readOnly = true)
    public SessaoResponse buscar(UUID usuarioId, UUID sessaoId) {
        return paraResponse(carregar(usuarioId, sessaoId));
    }

    @Transactional(readOnly = true)
    public Optional<SessaoResponse> emAndamento(UUID usuarioId) {
        return sessaoRepository.findFirstByUsuarioIdAndFimIsNull(usuarioId).map(this::paraResponse);
    }

    /**
     * Treinos finalizados entre as datas (inclusive), no fuso do usuário.
     * As datas viram instantes: "dia 10 em São Paulo" = de 10/00:00-03:00 até 11/00:00-03:00.
     */
    @Transactional(readOnly = true)
    public PaginaResponse<SessaoResumoResponse> historico(UUID usuarioId, LocalDate de, LocalDate ate, ZoneId fuso,
                                                         Pageable pageable) {
        if (de != null && ate != null && de.isAfter(ate)) {
            throw new RegraNegocioException("A data inicial não pode ser depois da final.");
        }
        Instant inicio = de == null ? Instant.EPOCH : de.atStartOfDay(fuso).toInstant();
        Instant fim = ate == null ? clock.instant().plus(Duration.ofDays(1)) : ate.plusDays(1).atStartOfDay(fuso).toInstant();
        var pagina = sessaoRepository
                .findByUsuarioIdAndFimIsNotNullAndInicioGreaterThanEqualAndInicioLessThan(usuarioId, inicio, fim, pageable)
                .map(SessaoService::paraResumo);
        return PaginaResponse.de(pagina);
    }

    @Transactional(readOnly = true)
    public Optional<UltimaExecucaoResponse> ultimaExecucao(UUID usuarioId, UUID exercicioId) {
        List<UUID> sessoes = serieRepository.sessoesComExercicio(usuarioId, exercicioId, Limit.of(1));
        if (sessoes.isEmpty()) {
            return Optional.empty();
        }
        SessaoTreino sessao = sessaoRepository.findById(sessoes.get(0)).orElseThrow();
        Map<UUID, ExercicioResumo> nomes = exercicioService.resumos(List.of(exercicioId));
        List<SerieResponse> series = serieRepository.findBySessaoIdAndExercicioIdOrderByNumero(sessao.getId(), exercicioId)
                .stream()
                .map(s -> paraResponse(s, nomes))
                .toList();
        return Optional.of(new UltimaExecucaoResponse(exercicioId, nome(nomes, exercicioId), sessao.getId(),
                sessao.getNome(), sessao.getInicio(), series));
    }

    // ------------------------------------------------------------------ API pública para outros módulos

    /** Id do treino aberto, sem montar a resposta inteira (usado pelo treino do dia). */
    @Transactional(readOnly = true)
    public Optional<UUID> idEmAndamento(UUID usuarioId) {
        return sessaoRepository.findFirstByUsuarioIdAndFimIsNull(usuarioId).map(SessaoTreino::getId);
    }

    /** Divisão do último treino finalizado entre as informadas (para o rodízio A → B → C). */
    @Transactional(readOnly = true)
    public Optional<UUID> ultimaDivisaoTreinada(UUID usuarioId, Set<UUID> divisaoIds) {
        if (divisaoIds.isEmpty()) {
            return Optional.empty();
        }
        return sessaoRepository.findFirstByUsuarioIdAndFimIsNotNullAndDivisaoIdInOrderByInicioDesc(usuarioId, divisaoIds)
                .map(SessaoTreino::getDivisaoId);
    }

    /** Treinos finalizados que começaram em [de, ate), com as séries (estatísticas). */
    @Transactional(readOnly = true)
    public List<SessaoResponse> finalizadasNoPeriodo(UUID usuarioId, Instant de, Instant ate) {
        return sessaoRepository
                .findByUsuarioIdAndFimIsNotNullAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(usuarioId, de, ate)
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    /** Início do último treino finalizado (lembrete de inatividade). */
    @Transactional(readOnly = true)
    public Optional<Instant> ultimoTreinoFinalizado(UUID usuarioId) {
        return sessaoRepository.findFirstByUsuarioIdAndFimIsNotNullOrderByInicioDesc(usuarioId).map(SessaoTreino::getInicio);
    }

    /** Início do último treino marcado como deload (para saber quando sugerir o próximo). */
    @Transactional(readOnly = true)
    public Optional<Instant> ultimoDeload(UUID usuarioId) {
        return sessaoRepository.findFirstByUsuarioIdAndDeloadTrueAndFimIsNotNullOrderByInicioDesc(usuarioId)
                .map(SessaoTreino::getInicio);
    }

    /** Sincronização: treinos alterados desde o instante (null = os dos últimos 90 dias). */
    @Transactional(readOnly = true)
    public List<SessaoResponse> alteradasDesde(UUID usuarioId, Instant desde) {
        List<SessaoTreino> sessoes = desde == null
                ? sessaoRepository.findByUsuarioIdAndInicioGreaterThanEqual(usuarioId,
                        clock.instant().minus(HISTORICO_SINCRONIZACAO_INICIAL))
                : sessaoRepository.findByUsuarioIdAndAtualizadoEmGreaterThanEqual(usuarioId, desde);
        return sessoes.stream().map(this::paraResponse).toList();
    }

    // ------------------------------------------------------------------ auxiliares

    private SessaoTreino carregar(UUID usuarioId, UUID sessaoId) {
        // Buscar por id E usuário: o treino de outra pessoa simplesmente "não existe" (404)
        return sessaoRepository.findByIdAndUsuarioId(sessaoId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Treino não encontrado."));
    }

    private static SessaoTreino doUsuario(SessaoTreino sessao, UUID usuarioId) {
        if (!sessao.getUsuarioId().equals(usuarioId)) {
            throw new ConflitoException("Este id já está em uso.");
        }
        return sessao;
    }

    /**
     * Horário informado pelo app (registro offline) ou agora. Recusa datas no futuro, com uma folga
     * para relógios de celular um pouco adiantados.
     */
    private Instant instanteDoCliente(Instant informado) {
        Instant agora = clock.instant();
        if (informado == null) {
            return agora;
        }
        if (informado.isAfter(agora.plus(TOLERANCIA_RELOGIO))) {
            throw new RegraNegocioException("O horário informado está no futuro. Confira o relógio do aparelho.");
        }
        return informado;
    }

    /** A linha do plano informada precisa ser da divisão que este treino está executando. */
    private void validarPrescricao(UUID usuarioId, SessaoTreino sessao, UUID exercicioPrescritoId) {
        if (sessao.getDivisaoId() == null) {
            throw new RegraNegocioException("Este treino não segue um plano; não informe exercicioPrescritoId.");
        }
        DivisaoResponse divisao = planoService.buscarDivisao(usuarioId, sessao.getDivisaoId());
        boolean pertence = divisao.exercicios().stream()
                .map(PrescricaoResponse::id)
                .anyMatch(exercicioPrescritoId::equals);
        if (!pertence) {
            throw new RegraNegocioException("O exercício prescrito informado não faz parte da divisão deste treino.");
        }
    }

    private SessaoResponse paraResponse(SessaoTreino sessao) {
        Map<UUID, ExercicioResumo> nomes = exercicioService.resumos(sessao.exercicioIds());
        List<SerieResponse> series = sessao.getSeries().stream()
                .sorted(Comparator.comparing(SerieExecutada::getConcluidaEm))
                .map(s -> paraResponse(s, nomes))
                .toList();
        return new SessaoResponse(sessao.getId(), sessao.getAtualizadoEm(), sessao.getDivisaoId(), sessao.getNome(),
                sessao.getInicio(), sessao.getFim(), sessao.isEmAndamento(), minutos(sessao), sessao.getRpeSessao(),
                sessao.isDeload(), sessao.getObservacao(), sessao.volumeTotalKg(), sessao.totalSeriesValidas(), series);
    }

    private static SessaoResumoResponse paraResumo(SessaoTreino sessao) {
        return new SessaoResumoResponse(sessao.getId(), sessao.getDivisaoId(), sessao.getNome(), sessao.getInicio(),
                sessao.getFim(), minutos(sessao), sessao.getRpeSessao(), sessao.isDeload(), sessao.volumeTotalKg(),
                sessao.totalSeriesValidas(), sessao.exercicioIds().size());
    }

    private static SerieResponse paraResponse(SerieExecutada s, Map<UUID, ExercicioResumo> nomes) {
        return new SerieResponse(s.getId(), s.getExercicioId(), nome(nomes, s.getExercicioId()),
                s.getExercicioPrescritoId(), s.getNumero(), s.getTipo(), s.getReps(), s.getCargaKg(), s.getRir(),
                s.getDescansoRealSeg(), s.getConcluidaEm());
    }

    private static String nome(Map<UUID, ExercicioResumo> nomes, UUID exercicioId) {
        ExercicioResumo resumo = nomes.get(exercicioId);
        return resumo == null ? null : resumo.nome();
    }

    private static Long minutos(SessaoTreino sessao) {
        Duration duracao = sessao.duracao();
        return duracao == null ? null : duracao.toMinutes();
    }
}
