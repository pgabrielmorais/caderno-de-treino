package br.com.cadernodetreino.api.sessao.api;

import br.com.cadernodetreino.api.sessao.application.SessaoService;
import br.com.cadernodetreino.api.sessao.dto.CorrecaoSerieRequest;
import br.com.cadernodetreino.api.sessao.dto.FinalizarSessaoRequest;
import br.com.cadernodetreino.api.sessao.dto.IniciarSessaoRequest;
import br.com.cadernodetreino.api.sessao.dto.SerieRequest;
import br.com.cadernodetreino.api.sessao.dto.SessaoResponse;
import br.com.cadernodetreino.api.sessao.dto.SessaoResumoResponse;
import br.com.cadernodetreino.api.shared.common.PaginaResponse;
import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/sessoes")
@Tag(name = "Sessões de treino", description = "Treino na academia: iniciar, registrar séries, finalizar e histórico")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class SessaoController {

    private final SessaoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inicia um treino",
            description = "Informe divisaoId para seguir o plano (ex.: Treino A) ou deixe vazio para um treino livre.")
    @ApiResponse(responseCode = "201", description = "Treino iniciado")
    @ApiResponse(responseCode = "404", description = "Divisão não encontrada")
    @ApiResponse(responseCode = "409", description = "Já existe um treino em andamento")
    public SessaoResponse iniciar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody IniciarSessaoRequest request) {
        return service.iniciar(UsuarioLogado.id(jwt), request);
    }

    @GetMapping("/em-andamento")
    @Operation(summary = "Treino aberto agora", description = "Para o app retomar o treino depois de fechado.")
    @ApiResponse(responseCode = "200", description = "Treino em andamento")
    @ApiResponse(responseCode = "204", description = "Nenhum treino aberto")
    public ResponseEntity<SessaoResponse> emAndamento(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.emAndamento(UsuarioLogado.id(jwt))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping
    @Operation(summary = "Histórico de treinos finalizados",
            description = "Filtro opcional por data (inclusive), no fuso informado. Mais recentes primeiro.")
    public PaginaResponse<SessaoResumoResponse> historico(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            // @DateTimeFormat(iso = DATE): aceita "2026-12-03" na URL
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
            @Parameter(description = "Fuso horário do usuário (IANA)", example = "America/Sao_Paulo")
            @RequestParam(defaultValue = "America/Sao_Paulo") ZoneId fuso,
            @ParameterObject @PageableDefault(size = 20, sort = "inicio", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.historico(UsuarioLogado.id(jwt), de, ate, fuso, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um treino com todas as séries")
    @ApiResponse(responseCode = "404", description = "Não existe ou é de outro usuário")
    public SessaoResponse buscar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.buscar(UsuarioLogado.id(jwt), id);
    }

    @PostMapping("/{id}/series")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra uma série", description = "O número da série (1ª, 2ª...) é calculado pela API.")
    @ApiResponse(responseCode = "201", description = "Série registrada; devolve o treino atualizado")
    @ApiResponse(responseCode = "422", description = "Treino finalizado, exercício indisponível ou prescrição de outra divisão")
    public SessaoResponse registrarSerie(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                         @PathVariable UUID id, @Valid @RequestBody SerieRequest request) {
        return service.registrarSerie(UsuarioLogado.id(jwt), id, request);
    }

    @PutMapping("/{id}/series/{serieId}")
    @Operation(summary = "Corrige uma série", description = "Vale também para treinos já finalizados.")
    public SessaoResponse corrigirSerie(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                        @PathVariable UUID id, @PathVariable UUID serieId,
                                        @Valid @RequestBody CorrecaoSerieRequest request) {
        return service.corrigirSerie(UsuarioLogado.id(jwt), id, serieId, request);
    }

    @DeleteMapping("/{id}/series/{serieId}")
    @Operation(summary = "Remove uma série")
    public SessaoResponse removerSerie(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                       @PathVariable UUID id, @PathVariable UUID serieId) {
        return service.removerSerie(UsuarioLogado.id(jwt), id, serieId);
    }

    @PostMapping("/{id}/finalizar")
    @Operation(summary = "Finaliza o treino", description = "Corpo opcional com o esforço percebido (RPE 1–10) e observação.")
    @ApiResponse(responseCode = "422", description = "Já finalizado, ou sem nenhuma série registrada")
    public SessaoResponse finalizar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                    // required = false: dá para chamar sem corpo nenhum
                                    @Valid @RequestBody(required = false) FinalizarSessaoRequest request) {
        return service.finalizar(UsuarioLogado.id(jwt), id, request == null ? FinalizarSessaoRequest.VAZIO : request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um treino", description = "Num treino em andamento, equivale a descartá-lo.")
    public void excluir(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.excluir(UsuarioLogado.id(jwt), id);
    }
}
