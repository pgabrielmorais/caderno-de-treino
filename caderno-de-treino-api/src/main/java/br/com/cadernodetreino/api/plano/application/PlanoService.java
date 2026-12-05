package br.com.cadernodetreino.api.plano.application;

import br.com.cadernodetreino.api.exercicio.application.ExercicioService;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioResumo;
import br.com.cadernodetreino.api.plano.domain.DivisaoTreino;
import br.com.cadernodetreino.api.plano.domain.ExercicioPrescrito;
import br.com.cadernodetreino.api.plano.domain.PlanoExcluidoEvent;
import br.com.cadernodetreino.api.plano.domain.PlanoTreino;
import br.com.cadernodetreino.api.plano.dto.DivisaoRequest;
import br.com.cadernodetreino.api.plano.dto.DivisaoResponse;
import br.com.cadernodetreino.api.plano.dto.PlanoRequest;
import br.com.cadernodetreino.api.plano.dto.PlanoResponse;
import br.com.cadernodetreino.api.plano.dto.PlanoResumoResponse;
import br.com.cadernodetreino.api.plano.dto.PrescricaoRequest;
import br.com.cadernodetreino.api.plano.dto.PrescricaoResponse;
import br.com.cadernodetreino.api.plano.infrastructure.PlanoRepository;
import br.com.cadernodetreino.api.shared.exception.ConflitoException;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Casos de uso do módulo plano.
 * <p>
 * Os métodos devolvem DTOs montados AQUI, dentro da transação. Como open-in-view está desligado,
 * as coleções LAZY (divisões, exercícios) só podem ser lidas enquanto a transação está aberta. Se o
 * controller tentasse ler depois, daria LazyInitializationException.
 */
@Service
@RequiredArgsConstructor
public class PlanoService {

    private final PlanoRepository repository;
    private final ExercicioService exercicioService;
    private final ApplicationEventPublisher eventos;
    private final Clock clock;

    // ------------------------------------------------------------------ consultas

    @Transactional(readOnly = true)
    public List<PlanoResumoResponse> listar(UUID usuarioId) {
        return repository.findByUsuarioIdOrderByAtivoDescCriadoEmDesc(usuarioId).stream()
                .map(p -> new PlanoResumoResponse(p.getId(), p.getNome(), p.getObjetivo(), p.isAtivo(),
                        p.getDivisoes().stream().map(DivisaoTreino::getNome).toList(), p.getCriadoEm()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PlanoResponse buscar(UUID usuarioId, UUID id) {
        return paraResponse(carregar(usuarioId, id));
    }

    // ------------------------------------------------------------------ comandos

    @Transactional
    public PlanoResponse criar(UUID usuarioId, PlanoRequest request) {
        // Idempotência: o app offline pode reenviar o mesmo POST. Se o id já existe, devolve o que já foi criado.
        if (request.id() != null) {
            Optional<PlanoTreino> existente = repository.findById(request.id());
            if (existente.isPresent()) {
                if (!existente.get().getUsuarioId().equals(usuarioId)) {
                    throw new ConflitoException("Este id já está em uso.");
                }
                return paraResponse(existente.get());
            }
        }
        PlanoTreino plano = new PlanoTreino(request.id(), usuarioId);
        aplicarRequest(usuarioId, plano, request);
        // O primeiro plano do usuário já nasce ativo
        if (!repository.existsByUsuarioIdAndAtivoTrue(usuarioId)) {
            plano.ativar();
        }
        // saveAndFlush: grava agora, para os ids das divisões/exercícios já irem na resposta
        return paraResponse(repository.saveAndFlush(plano));
    }

    @Transactional
    public PlanoResponse atualizar(UUID usuarioId, UUID id, PlanoRequest request) {
        PlanoTreino plano = carregar(usuarioId, id);
        // Concorrência otimista: o cliente diz qual versão estava editando. Se outra edição já gravou
        // uma versão mais nova, recusamos em vez de apagar o trabalho do outro dispositivo.
        if (request.versao() != null && !request.versao().equals(plano.getVersao())) {
            throw new ConflitoException("O plano foi alterado em outro dispositivo. Recarregue e tente de novo.");
        }
        aplicarRequest(usuarioId, plano, request);
        // Mesmo que só divisões/exercícios tenham mudado, o plano conta como alterado (sincronização)
        plano.registrarAlteracao(clock.instant());
        repository.flush();
        return paraResponse(plano);
    }

    @Transactional
    public void excluir(UUID usuarioId, UUID id) {
        // cascade: apaga divisões e prescrições junto. As sessões já feitas continuam (divisao_id vira NULL)
        repository.delete(carregar(usuarioId, id));
        eventos.publishEvent(new PlanoExcluidoEvent(id, usuarioId, clock.instant()));
    }

    @Transactional
    public PlanoResponse ativar(UUID usuarioId, UUID id) {
        carregar(usuarioId, id);   // garante que existe e é do usuário (senão, 404)
        repository.desativarOutros(usuarioId, id, clock.instant());
        // desativarOutros limpou o contexto do JPA (clearAutomatically): recarregamos o plano
        PlanoTreino plano = carregar(usuarioId, id);
        plano.ativar();
        repository.flush();   // para a resposta já trazer a versão nova
        return paraResponse(plano);
    }

    // ------------------------------------------------------------------ API pública para outros módulos

    @Transactional(readOnly = true)
    public Optional<PlanoResponse> buscarPlanoAtivo(UUID usuarioId) {
        return repository.findByUsuarioIdAndAtivoTrue(usuarioId).map(this::paraResponse);
    }

    @Transactional(readOnly = true)
    public DivisaoResponse buscarDivisao(UUID usuarioId, UUID divisaoId) {
        DivisaoTreino divisao = repository.buscarDivisao(usuarioId, divisaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Divisão de treino não encontrada."));
        Set<UUID> ids = divisao.getExercicios().stream().map(ExercicioPrescrito::getExercicioId)
                .collect(Collectors.toSet());
        return paraResponse(divisao, exercicioService.resumos(ids));
    }

    /** Sincronização: planos alterados desde o instante (null = todos). */
    @Transactional(readOnly = true)
    public List<PlanoResponse> alteradosDesde(UUID usuarioId, Instant desde) {
        List<PlanoTreino> planos = desde == null
                ? repository.findByUsuarioId(usuarioId)
                : repository.findByUsuarioIdAndAtualizadoEmGreaterThanEqual(usuarioId, desde);
        return planos.stream().map(this::paraResponse).toList();
    }

    // ------------------------------------------------------------------ montagem do plano

    /**
     * Aplica o request ao plano, MESCLANDO pelos ids em vez de apagar e recriar tudo.
     * <p>
     * Por que mesclar? As sessões de treino guardam o id da divisão e das prescrições que foram
     * executadas. Se cada edição recriasse tudo com ids novos, o histórico perderia o vínculo com o
     * plano (e o "treino do dia" não saberia qual divisão veio por último).
     */
    private void aplicarRequest(UUID usuarioId, PlanoTreino plano, PlanoRequest request) {
        exercicioService.validarUtilizaveis(usuarioId, request.exercicioIds());

        plano.atualizarDados(request.nome(), request.objetivo(), request.descricao(),
                request.dataInicio(), request.dataFim(), request.semanasAteDeload());

        plano.manterSomenteDivisoes(idsInformados(request.divisoes().stream().map(DivisaoRequest::id).toList()));

        int ordemDivisao = 1;
        for (DivisaoRequest dr : request.divisoes()) {
            // id conhecido → edita; id desconhecido (gerado pelo app) ou ausente → cria
            DivisaoTreino divisao = Optional.ofNullable(dr.id())
                    .flatMap(plano::divisao)
                    .orElseGet(() -> plano.novaDivisao(dr.id()));
            divisao.atualizar(dr.nome(), ordemDivisao++, dr.diasSemanaOuVazio());

            divisao.manterSomenteExercicios(idsInformados(dr.exercicios().stream().map(PrescricaoRequest::id).toList()));

            int ordemExercicio = 1;
            for (PrescricaoRequest pr : dr.exercicios()) {
                ExercicioPrescrito prescrito = Optional.ofNullable(pr.id())
                        .flatMap(divisao::exercicio)
                        .orElseGet(() -> divisao.novoExercicio(pr.id()));
                prescrito.aplicar(ordemExercicio++, pr.paraDominio());
            }
        }
    }

    private static Set<UUID> idsInformados(List<UUID> ids) {
        return ids.stream().filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private PlanoTreino carregar(UUID usuarioId, UUID id) {
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano não encontrado."));
    }

    // ------------------------------------------------------------------ conversão para DTO

    private PlanoResponse paraResponse(PlanoTreino plano) {
        // Uma consulta só para os nomes de todos os exercícios do plano
        Map<UUID, ExercicioResumo> nomes = exercicioService.resumos(plano.exercicioIds());
        List<DivisaoResponse> divisoes = plano.getDivisoes().stream()
                .sorted(Comparator.comparingInt(DivisaoTreino::getOrdem))
                .map(d -> paraResponse(d, nomes))
                .toList();
        return new PlanoResponse(plano.getId(), versao(plano), plano.getAtualizadoEm(), plano.getNome(), plano.getObjetivo(), plano.getDescricao(),
                plano.isAtivo(), plano.getDataInicio(), plano.getDataFim(), plano.getSemanasAteDeload(),
                divisoes, plano.getCriadoEm());
    }

    private static long versao(PlanoTreino plano) {
        return plano.getVersao() == null ? 0 : plano.getVersao();
    }

    private static DivisaoResponse paraResponse(DivisaoTreino divisao, Map<UUID, ExercicioResumo> nomes) {
        List<PrescricaoResponse> exercicios = divisao.getExercicios().stream()
                .sorted(Comparator.comparingInt(ExercicioPrescrito::getOrdem))
                .map(e -> new PrescricaoResponse(e.getId(), e.getOrdem(), e.getExercicioId(),
                        Optional.ofNullable(nomes.get(e.getExercicioId())).map(ExercicioResumo::nome).orElse(null),
                        e.getSeries(), e.getRepsMin(), e.getRepsMax(), e.getCargaKg(), e.getDescansoSeg(),
                        e.getRirAlvo(), e.getMetodo(), e.getIncrementoKg(), e.getGrupoConjugado(), e.getObservacao()))
                .toList();
        return new DivisaoResponse(divisao.getId(), divisao.getNome(), divisao.getOrdem(),
                List.copyOf(divisao.getDiasSemana()), exercicios);
    }
}
