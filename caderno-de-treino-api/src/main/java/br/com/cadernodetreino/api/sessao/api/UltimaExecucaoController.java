package br.com.cadernodetreino.api.sessao.api;

import br.com.cadernodetreino.api.sessao.application.SessaoService;
import br.com.cadernodetreino.api.sessao.dto.UltimaExecucaoResponse;
import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * A rota fica embaixo de /exercicios (é uma informação SOBRE o exercício), mas os dados vêm das
 * sessões. Por isso o controller mora no módulo sessao: o módulo exercicio não precisa saber que
 * sessões existem.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Sessões de treino")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class UltimaExecucaoController {

    private final SessaoService service;

    @GetMapping("/api/v1/exercicios/{id}/ultima-execucao")
    @Operation(summary = "Séries da última vez que fiz este exercício",
            description = "Considera só treinos finalizados. Útil para escolher a carga de hoje.")
    @ApiResponse(responseCode = "200", description = "Séries do último treino com o exercício")
    @ApiResponse(responseCode = "204", description = "Ainda não fez este exercício")
    public ResponseEntity<UltimaExecucaoResponse> ultimaExecucao(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.ultimaExecucao(UsuarioLogado.id(jwt), id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
