package br.com.cadernodetreino.api.plano.api;

import br.com.cadernodetreino.api.plano.application.PlanoService;
import br.com.cadernodetreino.api.plano.dto.PlanoRequest;
import br.com.cadernodetreino.api.plano.dto.PlanoResponse;
import br.com.cadernodetreino.api.plano.dto.PlanoResumoResponse;
import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/planos")
@Tag(name = "Planos de treino", description = "Planos, divisões (A/B/C...) e exercícios prescritos")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class PlanoController {

    private final PlanoService service;

    @GetMapping
    @Operation(summary = "Lista os planos do usuário", description = "O plano ativo vem primeiro.")
    public List<PlanoResumoResponse> listar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.listar(UsuarioLogado.id(jwt));
    }

    @GetMapping("/ativo")
    @Operation(summary = "Mostra o plano ativo")
    @ApiResponse(responseCode = "200", description = "Plano ativo")
    @ApiResponse(responseCode = "204", description = "O usuário não tem plano ativo")
    public ResponseEntity<PlanoResponse> ativo(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        // ResponseEntity permite escolher o status em tempo de execução: 200 com corpo ou 204 sem corpo
        return service.buscarPlanoAtivo(UsuarioLogado.id(jwt))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um plano com divisões e exercícios")
    @ApiResponse(responseCode = "404", description = "Não existe ou é de outro usuário")
    public PlanoResponse buscar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.buscar(UsuarioLogado.id(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um plano completo",
            description = "Envie o plano com todas as divisões e exercícios de uma vez. "
                    + "A ordem nas listas define a ordem do treino. O primeiro plano do usuário já nasce ativo.")
    @ApiResponse(responseCode = "201", description = "Criado")
    @ApiResponse(responseCode = "422", description = "Exercício inexistente/indisponível ou datas inválidas")
    public PlanoResponse criar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody PlanoRequest request) {
        return service.criar(UsuarioLogado.id(jwt), request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita um plano",
            description = "Envie o estado final. Divisões/exercícios com id são atualizados, sem id são criados "
                    + "e os que não vierem são removidos.")
    public PlanoResponse atualizar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                   @PathVariable UUID id, @Valid @RequestBody PlanoRequest request) {
        return service.atualizar(UsuarioLogado.id(jwt), id, request);
    }

    @PostMapping("/{id}/ativar")
    @Operation(summary = "Torna este o plano ativo", description = "O plano ativo anterior é desativado.")
    public PlanoResponse ativar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.ativar(UsuarioLogado.id(jwt), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um plano", description = "Os treinos já realizados continuam no histórico.")
    public void excluir(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.excluir(UsuarioLogado.id(jwt), id);
    }
}
