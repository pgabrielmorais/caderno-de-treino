package br.com.cadernodetreino.api.estatistica.application;

import br.com.cadernodetreino.api.estatistica.domain.CalculadoraRecordes;
import br.com.cadernodetreino.api.estatistica.domain.CalculadoraRecordes.Chave;
import br.com.cadernodetreino.api.estatistica.domain.NovoRecorde;
import br.com.cadernodetreino.api.estatistica.domain.RecordePessoal;
import br.com.cadernodetreino.api.estatistica.domain.SerieAvaliada;
import br.com.cadernodetreino.api.estatistica.dto.EvolucaoPontoResponse;
import br.com.cadernodetreino.api.estatistica.dto.FrequenciaResponse;
import br.com.cadernodetreino.api.estatistica.dto.RecordeResponse;
import br.com.cadernodetreino.api.estatistica.dto.SemanaVolumeResponse;
import br.com.cadernodetreino.api.estatistica.infrastructure.MelhorMarca;
import br.com.cadernodetreino.api.estatistica.infrastructure.RecordeRepository;
import br.com.cadernodetreino.api.exercicio.application.ExercicioService;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscular;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscularAlvo;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioResumo;
import br.com.cadernodetreino.api.sessao.application.SessaoService;
import br.com.cadernodetreino.api.sessao.domain.SessaoFinalizadaEvent;
import br.com.cadernodetreino.api.sessao.domain.TipoSerie;
import br.com.cadernodetreino.api.sessao.dto.SerieResponse;
import br.com.cadernodetreino.api.sessao.dto.SessaoResponse;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Recordes, volume semanal, evolução e frequência.
 * <p>
 * Só os RECORDES são gravados (para avisar "novo recorde!" na hora e guardar o histórico). Volume,
 * evolução e frequência são calculados na consulta a partir das séries, então nunca ficam
 * desatualizados quando uma série é corrigida.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EstatisticaService {

    private static final BigDecimal PESO_SECUNDARIO = new BigDecimal("0.5");

    private final RecordeRepository recordes;
    private final SessaoService sessaoService;
    private final ExercicioService exercicioService;
    private final Clock clock;

    // ------------------------------------------------------------------ recordes (reação ao evento)

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoFinalizarSessao(SessaoFinalizadaEvent evento) {
        try {
            registrarRecordes(evento.usuarioId(), evento.sessaoId());
        } catch (RuntimeException e) {
            log.warn("Não foi possível calcular os recordes da sessão {}", evento.sessaoId(), e);
        }
    }

    void registrarRecordes(UUID usuarioId, UUID sessaoId) {
        SessaoResponse sessao = sessaoService.buscar(usuarioId, sessaoId);
        List<SerieAvaliada> series = sessao.series().stream()
                .filter(s -> s.tipo() != TipoSerie.AQUECIMENTO)
                .map(s -> new SerieAvaliada(s.id(), s.exercicioId(), s.reps(), s.cargaKg(), s.concluidaEm()))
                .toList();
        if (series.isEmpty()) {
            return;
        }
        Set<UUID> exercicioIds = series.stream().map(SerieAvaliada::exercicioId).collect(Collectors.toSet());
        Map<Chave, BigDecimal> melhores = recordes.melhores(usuarioId, exercicioIds).stream()
                .collect(Collectors.toMap(m -> new Chave(m.exercicioId(), m.tipo()), MelhorMarca::valor));
        for (NovoRecorde r : CalculadoraRecordes.novosRecordes(series, melhores)) {
            recordes.save(new RecordePessoal(usuarioId, sessaoId, r));
        }
    }

    // ------------------------------------------------------------------ consultas

    /** O recorde atual (o maior) de cada exercício em cada tipo. */
    @Transactional(readOnly = true)
    public List<RecordeResponse> recordesAtuais(UUID usuarioId) {
        Map<Chave, RecordePessoal> atuais = new HashMap<>();
        for (RecordePessoal r : recordes.findByUsuarioId(usuarioId)) {
            atuais.merge(new Chave(r.getExercicioId(), r.getTipo()), r,
                    (a, b) -> a.getValor().compareTo(b.getValor()) >= 0 ? a : b);
        }
        return paraResponse(atuais.values().stream().toList());
    }

    /** Recordes batidos num treino ("novo recorde!" logo depois de finalizar). */
    @Transactional(readOnly = true)
    public List<RecordeResponse> recordesDaSessao(UUID usuarioId, UUID sessaoId) {
        return paraResponse(recordes.findByUsuarioIdAndSessaoId(usuarioId, sessaoId));
    }

    /** Volume das últimas {@code semanas} semanas (incluindo a atual), da mais antiga para a mais nova. */
    @Transactional(readOnly = true)
    public List<SemanaVolumeResponse> volumeSemanal(UUID usuarioId, int semanas, ZoneId fuso) {
        if (semanas < 1 || semanas > 52) {
            throw new RegraNegocioException("Informe entre 1 e 52 semanas.");
        }
        LocalDate segundaAtual = LocalDate.now(clock.withZone(fuso)).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate primeira = segundaAtual.minusWeeks(semanas - 1L);
        List<SessaoResponse> sessoes = sessaoService.finalizadasNoPeriodo(usuarioId,
                primeira.atStartOfDay(fuso).toInstant(), segundaAtual.plusWeeks(1).atStartOfDay(fuso).toInstant());

        Set<UUID> exercicioIds = sessoes.stream().flatMap(s -> s.series().stream()).map(SerieResponse::exercicioId)
                .collect(Collectors.toSet());
        Map<UUID, List<GrupoMuscularAlvo>> grupos = exercicioService.grupos(exercicioIds);

        Map<LocalDate, List<SessaoResponse>> porSemana = sessoes.stream().collect(Collectors.groupingBy(
                s -> s.inicio().atZone(fuso).toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))));

        return primeira.datesUntil(segundaAtual.plusWeeks(1), java.time.Period.ofWeeks(1))
                .map(semana -> {
                    List<SessaoResponse> doPeriodo = porSemana.getOrDefault(semana, List.of());
                    Map<GrupoMuscular, BigDecimal> seriesPorGrupo = new EnumMap<>(GrupoMuscular.class);
                    BigDecimal volume = BigDecimal.ZERO;
                    for (SessaoResponse s : doPeriodo) {
                        volume = volume.add(s.volumeTotalKg());
                        for (SerieResponse serie : s.series()) {
                            if (serie.tipo() == TipoSerie.AQUECIMENTO) {
                                continue;
                            }
                            for (GrupoMuscularAlvo g : grupos.getOrDefault(serie.exercicioId(), List.of())) {
                                seriesPorGrupo.merge(g.getGrupoMuscular(),
                                        g.isPrincipal() ? BigDecimal.ONE : PESO_SECUNDARIO, BigDecimal::add);
                            }
                        }
                    }
                    return new SemanaVolumeResponse(semana, doPeriodo.size(), volume, seriesPorGrupo);
                })
                .toList();
    }

    /** Um ponto por treino em que o exercício foi feito. */
    @Transactional(readOnly = true)
    public List<EvolucaoPontoResponse> evolucao(UUID usuarioId, UUID exercicioId, LocalDate de, LocalDate ate,
                                                ZoneId fuso) {
        LocalDate fim = ate != null ? ate : LocalDate.now(clock.withZone(fuso));
        LocalDate inicio = de != null ? de : fim.minusMonths(6);
        if (inicio.isAfter(fim)) {
            throw new RegraNegocioException("A data inicial não pode ser depois da final.");
        }
        return sessaoService.finalizadasNoPeriodo(usuarioId, inicio.atStartOfDay(fuso).toInstant(),
                        fim.plusDays(1).atStartOfDay(fuso).toInstant()).stream()
                .map(s -> ponto(s, exercicioId, fuso))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Transactional(readOnly = true)
    public FrequenciaResponse frequencia(UUID usuarioId, int dias, ZoneId fuso) {
        if (dias < 7 || dias > 366) {
            throw new RegraNegocioException("Informe entre 7 e 366 dias.");
        }
        LocalDate hoje = LocalDate.now(clock.withZone(fuso));
        LocalDate inicio = hoje.minusDays(dias - 1L);
        // Busca um ano para calcular a sequência mesmo quando o período pedido é curto
        LocalDate inicioBusca = inicio.isBefore(hoje.minusWeeks(52)) ? inicio : hoje.minusWeeks(52);
        List<SessaoResponse> sessoes = sessaoService.finalizadasNoPeriodo(usuarioId,
                inicioBusca.atStartOfDay(fuso).toInstant(), hoje.plusDays(1).atStartOfDay(fuso).toInstant());

        TreeSet<LocalDate> todosOsDias = sessoes.stream().map(s -> s.inicio().atZone(fuso).toLocalDate())
                .collect(Collectors.toCollection(TreeSet::new));
        List<LocalDate> noPeriodo = List.copyOf(todosOsDias.subSet(inicio, true, hoje, true));
        long treinosNoPeriodo = sessoes.stream().filter(s -> !s.inicio().atZone(fuso).toLocalDate().isBefore(inicio)).count();

        Set<LocalDate> semanasComTreino = new HashSet<>();
        todosOsDias.forEach(d -> semanasComTreino.add(d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))));
        LocalDate semana = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if (!semanasComTreino.contains(semana)) {
            semana = semana.minusWeeks(1);   // a semana atual ainda pode ter treino; não quebra a sequência
        }
        int sequencia = 0;
        while (semanasComTreino.contains(semana)) {
            sequencia++;
            semana = semana.minusWeeks(1);
        }
        double media = Math.round(treinosNoPeriodo * 7.0 / dias * 10) / 10.0;
        return new FrequenciaResponse(inicio, hoje, noPeriodo, (int) treinosNoPeriodo, sequencia, media);
    }

    // ------------------------------------------------------------------ auxiliares

    private static EvolucaoPontoResponse ponto(SessaoResponse sessao, UUID exercicioId, ZoneId fuso) {
        List<SerieResponse> series = sessao.series().stream()
                .filter(s -> s.exercicioId().equals(exercicioId) && s.tipo() != TipoSerie.AQUECIMENTO)
                .toList();
        if (series.isEmpty()) {
            return null;
        }
        BigDecimal cargaMax = BigDecimal.ZERO;
        BigDecimal umRm = null;
        BigDecimal volume = BigDecimal.ZERO;
        SerieResponse melhor = series.get(0);
        for (SerieResponse s : series) {
            cargaMax = cargaMax.max(s.cargaKg());
            volume = volume.add(s.cargaKg().multiply(BigDecimal.valueOf(s.reps())));
            if (s.reps() > 0 && s.reps() <= 12 && s.cargaKg().signum() > 0) {
                BigDecimal estimado = CalculadoraRecordes.umRmEstimado(s.cargaKg(), s.reps());
                umRm = umRm == null ? estimado : umRm.max(estimado);
            }
            if (s.cargaKg().multiply(BigDecimal.valueOf(s.reps()))
                    .compareTo(melhor.cargaKg().multiply(BigDecimal.valueOf(melhor.reps()))) > 0) {
                melhor = s;
            }
        }
        return new EvolucaoPontoResponse(sessao.inicio().atZone(fuso).toLocalDate(), sessao.id(), cargaMax, umRm,
                volume.setScale(2, RoundingMode.HALF_UP), series.size(),
                melhor.cargaKg().stripTrailingZeros().toPlainString() + " kg × " + melhor.reps());
    }

    private List<RecordeResponse> paraResponse(List<RecordePessoal> lista) {
        Map<UUID, ExercicioResumo> nomes = exercicioService.resumos(
                lista.stream().map(RecordePessoal::getExercicioId).collect(Collectors.toSet()));
        return lista.stream()
                .sorted(Comparator.comparing((RecordePessoal r) -> {
                            ExercicioResumo e = nomes.get(r.getExercicioId());
                            return e == null ? "" : e.nome();
                        })
                        .thenComparing(RecordePessoal::getTipo))
                .map(r -> new RecordeResponse(r.getExercicioId(),
                        nomes.containsKey(r.getExercicioId()) ? nomes.get(r.getExercicioId()).nome() : null,
                        r.getTipo(), r.getValor(), r.getAlcancadoEm(), r.getSessaoId()))
                .toList();
    }
}
