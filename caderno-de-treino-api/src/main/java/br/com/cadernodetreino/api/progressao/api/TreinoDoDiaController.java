package br.com.cadernodetreino.api.progressao.api;

import br.com.cadernodetreino.api.progressao.application.TreinoDoDiaService;
import br.com.cadernodetreino.api.progressao.dto.TreinoDoDiaResponse;
import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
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

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/treino-do-dia")
@Tag(name = "Treino do dia", description = "Divisão a treinar hoje, cargas sugeridas e aviso de deload")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class TreinoDoDiaController {

    private final TreinoDoDiaService service;
    private final Clock clock;

    @GetMapping
    @Operation(summary = "Qual divisão treinar",
            description = "Usa a agenda do plano ativo (dias da semana); sem agenda, segue o rodízio A → B → C. "
                    + "O campo motivo explica a escolha.")
    public TreinoDoDiaResponse sugerir(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Data a considerar (padrão: hoje no fuso informado)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @Parameter(description = "Fuso horário do usuário (IANA)", example = "America/Sao_Paulo")
            @RequestParam(defaultValue = "America/Sao_Paulo") ZoneId fuso,
            @Parameter(description = "Opcional: treinar outra divisão do plano ativo hoje")
            @RequestParam(required = false) UUID divisaoId) {
        // O relógio da API é UTC: às 22h de Brasília já é "amanhã" em UTC. Por isso o fuso importa.
        LocalDate dia = data != null ? data : LocalDate.now(clock.withZone(fuso));
        return service.sugerir(UsuarioLogado.id(jwt), dia, divisaoId);
    }
}
