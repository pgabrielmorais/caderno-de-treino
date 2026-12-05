package br.com.cadernodetreino.api.exercicio.api;

import br.com.cadernodetreino.api.exercicio.application.ExercicioService;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioFiltro;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioRequest;
import br.com.cadernodetreino.api.exercicio.dto.ExercicioResponse;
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
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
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

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/exercicios")
@Tag(name = "Exercícios", description = "Catálogo global e exercícios personalizados")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class ExercicioController {

    private final ExercicioService service;

    @GetMapping
    @Operation(summary = "Lista exercícios",
            description = "Catálogo global + exercícios do usuário, com filtros opcionais. "
                    + "Paginação: ?page=0&size=20&sort=nome,asc")
    public PaginaResponse<ExercicioResponse> listar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            // @ParameterObject: o Swagger mostra cada campo do record como um parâmetro da URL
            @ParameterObject ExercicioFiltro filtro,
            // @PageableDefault: valores usados quando o cliente não manda page/size/sort
            @ParameterObject @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return service.listar(UsuarioLogado.id(jwt), filtro, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um exercício")
    @ApiResponse(responseCode = "404", description = "Não existe ou é de outro usuário")
    public ExercicioResponse buscar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                    @PathVariable UUID id) {
        return service.buscar(UsuarioLogado.id(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um exercício personalizado")
    @ApiResponse(responseCode = "201", description = "Criado")
    @ApiResponse(responseCode = "409", description = "Já existe um exercício com esse nome")
    @ApiResponse(responseCode = "422", description = "Sem grupo principal ou grupo repetido")
    public ExercicioResponse criar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody ExercicioRequest request) {
        return service.criar(UsuarioLogado.id(jwt), request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera um exercício personalizado")
    @ApiResponse(responseCode = "403", description = "Exercício do catálogo global")
    public ExercicioResponse atualizar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                       @PathVariable UUID id, @Valid @RequestBody ExercicioRequest request) {
        return service.atualizar(UsuarioLogado.id(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove um exercício personalizado",
            description = "Exclusão lógica: some das listas, mas o histórico de treinos continua mostrando o nome.")
    @ApiResponse(responseCode = "403", description = "Exercício do catálogo global")
    public void desativar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.desativar(UsuarioLogado.id(jwt), id);
    }
}
