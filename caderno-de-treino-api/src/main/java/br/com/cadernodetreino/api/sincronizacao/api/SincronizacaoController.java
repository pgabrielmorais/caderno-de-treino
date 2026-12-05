package br.com.cadernodetreino.api.sincronizacao.api;

import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import br.com.cadernodetreino.api.sincronizacao.application.SincronizacaoService;
import br.com.cadernodetreino.api.sincronizacao.dto.SincronizacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/sync")
@Tag(name = "Sincronização", description = "Para o app offline baixar o que mudou")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class SincronizacaoController {

    private final SincronizacaoService service;

    @GetMapping
    @Operation(summary = "O que mudou desde a última sincronização",
            description = "Sem 'desde': carga inicial (catálogo, planos e treinos dos últimos 90 dias). "
                    + "Com 'desde': só o que mudou. Guarde o 'proximoDesde' da resposta para a próxima chamada.")
    public SincronizacaoResponse sincronizar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Instante ISO-8601 recebido em proximoDesde", example = "2026-12-04T10:15:30Z")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant desde) {
        return service.alteracoesDesde(UsuarioLogado.id(jwt), desde);
    }
}
