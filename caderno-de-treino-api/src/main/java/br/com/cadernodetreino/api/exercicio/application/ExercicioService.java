package br.com.cadernodetreino.api.exercicio.application;

import br.com.cadernodetreino.api.exercicio.domain.Exercicio;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioFiltro;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioRequest;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioResponse;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioResumo;
import br.com.cadernodetreino.api.exercicio.infrastructure.ExercicioRepository;
import br.com.cadernodetreino.api.exercicio.infrastructure.ExercicioSpecs;
import br.com.cadernodetreino.api.shared.common.PaginaResponse;
import br.com.cadernodetreino.api.shared.exception.AcessoNegadoException;
import br.com.cadernodetreino.api.shared.exception.ConflitoException;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscularAlvo;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExercicioService {

    private final ExercicioRepository repository;

    // ------------------------------------------------------------------ usado pelo controller

    @Transactional(readOnly = true)
    public PaginaResponse<ExercicioResponse> listar(UUID usuarioId, ExercicioFiltro filtro, Pageable pageable) {
        var spec = ExercicioSpecs.busca(usuarioId, filtro.grupo(), filtro.equipamento(), filtro.q(),
                filtro.apenasPersonalizados());
        // page.map converte cada entidade em DTO mantendo os dados de paginação
        return PaginaResponse.de(repository.findAll(spec, pageable).map(ExercicioResponse::de));
    }

    @Transactional(readOnly = true)
    public ExercicioResponse buscar(UUID usuarioId, UUID id) {
        return ExercicioResponse.de(buscarVisivel(usuarioId, id));
    }

    @Transactional
    public ExercicioResponse criar(UUID usuarioId, ExercicioRequest request) {
        // Idempotência: reenvio do app offline com o mesmo id devolve o exercício já criado
        if (request.id() != null) {
            var existente = repository.findById(request.id());
            if (existente.isPresent()) {
                if (!existente.get().pertenceA(usuarioId)) {
                    throw new ConflitoException("Este id já está em uso.");
                }
                return ExercicioResponse.de(existente.get());
            }
        }
        validarNomeLivre(usuarioId, request.nome(), null);
        Exercicio exercicio = Exercicio.personalizado(request.id(), usuarioId, request.nome(), request.equipamento(),
                request.tipo(), request.instrucoes(), request.gruposDominio());
        return ExercicioResponse.de(repository.saveAndFlush(exercicio));
    }

    @Transactional
    public ExercicioResponse atualizar(UUID usuarioId, UUID id, ExercicioRequest request) {
        Exercicio exercicio = buscarEditavel(usuarioId, id);
        if (request.versao() != null && !request.versao().equals(exercicio.getVersao())) {
            throw new ConflitoException("O exercício foi alterado em outro dispositivo. Recarregue e tente de novo.");
        }
        validarNomeLivre(usuarioId, request.nome(), id);
        exercicio.atualizar(request.nome(), request.equipamento(), request.tipo(), request.instrucoes(),
                request.gruposDominio());
        repository.flush();   // grava já, para a resposta trazer a versão nova
        return ExercicioResponse.de(exercicio);
    }

    @Transactional
    public void desativar(UUID usuarioId, UUID id) {
        buscarEditavel(usuarioId, id).desativar();
    }

    // ------------------------------------------------------------------ API pública para outros módulos

    /**
     * Garante que todos os exercícios existem, estão ativos e o usuário pode usá-los.
     * Usado por plano (ao montar um treino) e sessao (ao registrar uma série).
     */
    @Transactional(readOnly = true)
    public void validarUtilizaveis(UUID usuarioId, Collection<UUID> ids) {
        Map<UUID, Exercicio> encontrados = repository.findAllById(ids).stream()
                .collect(Collectors.toMap(Exercicio::getId, Function.identity()));
        for (UUID id : ids) {
            Exercicio e = encontrados.get(id);
            if (e == null || !e.isAtivo() || !e.visivelPara(usuarioId)) {
                throw new RegraNegocioException("Exercício " + id + " não existe ou não está disponível.");
            }
        }
    }

    /** Nomes dos exercícios (inclusive desativados, para o histórico continuar legível). */
    @Transactional(readOnly = true)
    public Map<UUID, ExercicioResumo> resumos(Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return repository.findAllById(ids).stream()
                .collect(Collectors.toMap(Exercicio::getId, e -> new ExercicioResumo(e.getId(), e.getNome())));
    }

    /**
     * Sincronização: exercícios que o usuário enxerga (catálogo + os dele, inclusive desativados)
     * alterados desde o instante. desde = null → todos.
     */
    @Transactional(readOnly = true)
    public List<ExercicioResponse> alteradosDesde(UUID usuarioId, Instant desde) {
        return repository.visiveisAlteradosDesde(usuarioId, desde == null ? Instant.EPOCH : desde).stream()
                .map(ExercicioResponse::de)
                .toList();
    }

    /** Grupos musculares de cada exercício (para o módulo estatistica calcular volume por músculo). */
    @Transactional(readOnly = true)
    public Map<UUID, List<GrupoMuscularAlvo>> grupos(Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return repository.findAllById(ids).stream()
                .collect(Collectors.toMap(Exercicio::getId, e -> List.copyOf(e.getGrupos())));
    }

    // ------------------------------------------------------------------ auxiliares

    private Exercicio buscarVisivel(UUID usuarioId, UUID id) {
        return repository.findById(id)
                .filter(e -> e.visivelPara(usuarioId))
                // exercício de outro usuário = 404, para não revelar que ele existe
                .orElseThrow(() -> new RecursoNaoEncontradoException("Exercício não encontrado."));
    }

    private Exercicio buscarEditavel(UUID usuarioId, UUID id) {
        Exercicio exercicio = buscarVisivel(usuarioId, id);
        if (!exercicio.pertenceA(usuarioId)) {
            throw new AcessoNegadoException("Exercícios do catálogo não podem ser alterados. Crie um personalizado.");
        }
        if (!exercicio.isAtivo()) {
            throw new RecursoNaoEncontradoException("Exercício não encontrado.");
        }
        return exercicio;
    }

    private void validarNomeLivre(UUID usuarioId, String nome, UUID idAtual) {
        String nomeLimpo = nome.trim();
        boolean usadoNoCatalogo = repository.existsByUsuarioIdIsNullAndAtivoTrueAndNomeIgnoreCase(nomeLimpo);
        boolean usadoPeloUsuario = idAtual == null
                ? repository.existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCase(usuarioId, nomeLimpo)
                : repository.existsByUsuarioIdAndAtivoTrueAndNomeIgnoreCaseAndIdNot(usuarioId, nomeLimpo, idAtual);
        if (usadoNoCatalogo || usadoPeloUsuario) {
            throw new ConflitoException("Já existe um exercício chamado \"" + nomeLimpo + "\".");
        }
    }
}
