package br.com.cadernodetreino.api.corpo.api;

import br.com.cadernodetreino.api.corpo.application.CorpoService;
import br.com.cadernodetreino.api.corpo.dto.FotoResponse;
import br.com.cadernodetreino.api.corpo.dto.FotoUploadRequest;
import br.com.cadernodetreino.api.corpo.dto.FotoUploadResponse;
import br.com.cadernodetreino.api.corpo.dto.MedidaRequest;
import br.com.cadernodetreino.api.corpo.dto.MedidaResponse;
import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/medidas")
@Tag(name = "Corpo", description = "Peso, % de gordura, medidas e fotos de progresso")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class CorpoController {

    private final CorpoService service;

    @GetMapping
    @Operation(summary = "Medições no período", description = "Padrão: último ano. Ordem cronológica (para gráfico).")
    public List<MedidaResponse> listar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return service.listarMedidas(UsuarioLogado.id(jwt), de, ate);
    }

    @PostMapping
    @Operation(summary = "Registra a medição do dia", description = "Se já existir uma na mesma data, ela é atualizada.")
    @ApiResponse(responseCode = "422", description = "Nenhum valor informado")
    public MedidaResponse registrar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody MedidaRequest request) {
        return service.registrar(UsuarioLogado.id(jwt), request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corrige uma medição")
    @ApiResponse(responseCode = "409", description = "Já existe outra medição na nova data")
    public MedidaResponse atualizar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                    @Valid @RequestBody MedidaRequest request) {
        return service.atualizar(UsuarioLogado.id(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma medição")
    public void excluir(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.excluirMedida(UsuarioLogado.id(jwt), id);
    }

    @PostMapping("/fotos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Pede uma URL para enviar uma foto",
            description = "Depois, envie o arquivo com HTTP PUT direto na uploadUrl, com o mesmo Content-Type. "
                    + "A imagem não passa pela API.")
    @ApiResponse(responseCode = "503", description = "Armazenamento de fotos não configurado no servidor")
    public FotoUploadResponse criarEnvio(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody FotoUploadRequest request) {
        return service.criarEnvioDeFoto(UsuarioLogado.id(jwt), request);
    }

    @GetMapping("/fotos")
    @Operation(summary = "Fotos no período", description = "Cada foto vem com uma URL temporária (1 hora) para exibir.")
    public List<FotoResponse> fotos(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return service.listarFotos(UsuarioLogado.id(jwt), de, ate);
    }

    @DeleteMapping("/fotos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma foto (do banco e do storage)")
    public void excluirFoto(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.excluirFoto(UsuarioLogado.id(jwt), id);
    }
}
