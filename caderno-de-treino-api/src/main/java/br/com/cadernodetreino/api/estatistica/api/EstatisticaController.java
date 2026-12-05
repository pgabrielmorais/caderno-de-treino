package br.com.cadernodetreino.api.estatistica.api;

import br.com.cadernodetreino.api.estatistica.application.EstatisticaService;
import br.com.cadernodetreino.api.estatistica.dto.EvolucaoPontoResponse;
import br.com.cadernodetreino.api.estatistica.dto.FrequenciaResponse;
import br.com.cadernodetreino.api.estatistica.dto.RecordeResponse;
import br.com.cadernodetreino.api.estatistica.dto.SemanaVolumeResponse;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/estatisticas")
@Tag(name = "Estatísticas", description = "Recordes, volume por músculo, evolução e frequência")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class EstatisticaController {

    private final EstatisticaService service;

    @GetMapping("/recordes")
    @Operation(summary = "Recordes pessoais atuais", description = "O melhor valor de cada exercício em cada tipo.")
    public List<RecordeResponse> recordes(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.recordesAtuais(UsuarioLogado.id(jwt));
    }

    @GetMapping("/recordes/sessao/{sessaoId}")
    @Operation(summary = "Recordes batidos num treino",
            description = "Chame logo depois de finalizar o treino para mostrar \"novo recorde!\".")
    public List<RecordeResponse> recordesDaSessao(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                                  @PathVariable UUID sessaoId) {
        return service.recordesDaSessao(UsuarioLogado.id(jwt), sessaoId);
    }

    @GetMapping("/volume-semanal")
    @Operation(summary = "Séries por grupo muscular por semana",
            description = "Músculo principal conta 1 série; secundário conta 0,5. Aquecimento não conta.")
    public List<SemanaVolumeResponse> volumeSemanal(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "8") int semanas,
            @Parameter(example = "America/Sao_Paulo") @RequestParam(defaultValue = "America/Sao_Paulo") ZoneId fuso) {
        return service.volumeSemanal(UsuarioLogado.id(jwt), semanas, fuso);
    }

    @GetMapping("/exercicios/{exercicioId}/evolucao")
    @Operation(summary = "Evolução de um exercício", description = "Padrão: últimos 6 meses. Um ponto por treino.")
    public List<EvolucaoPontoResponse> evolucao(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID exercicioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
            @RequestParam(defaultValue = "America/Sao_Paulo") ZoneId fuso) {
        return service.evolucao(UsuarioLogado.id(jwt), exercicioId, de, ate, fuso);
    }

    @GetMapping("/frequencia")
    @Operation(summary = "Dias treinados e sequência", description = "Para o calendário (heatmap) e a sequência de semanas.")
    public FrequenciaResponse frequencia(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "90") int dias,
            @RequestParam(defaultValue = "America/Sao_Paulo") ZoneId fuso) {
        return service.frequencia(UsuarioLogado.id(jwt), dias, fuso);
    }
}
