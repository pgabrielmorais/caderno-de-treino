package br.com.cadernodetreino.api.notificacao.api;

import br.com.cadernodetreino.api.notificacao.application.NotificacaoService;
import br.com.cadernodetreino.api.notificacao.dto.DispositivoRequest;
import br.com.cadernodetreino.api.notificacao.dto.LembreteRequest;
import br.com.cadernodetreino.api.notificacao.dto.LembreteResponse;
import br.com.cadernodetreino.api.notificacao.dto.PreferenciaRequest;
import br.com.cadernodetreino.api.notificacao.dto.PreferenciaResponse;
import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notificacoes")
@Tag(name = "Notificações", description = "Aparelhos para push, lembretes de treino e preferências de aviso")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class NotificacaoController {

    private final NotificacaoService service;

    @PostMapping("/dispositivos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Registra o aparelho para receber push", description = "Pode ser chamado várias vezes (upsert pelo token).")
    public void registrarDispositivo(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody DispositivoRequest request) {
        service.registrarDispositivo(UsuarioLogado.id(jwt), request);
    }

    @DeleteMapping("/dispositivos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove o aparelho (no logout)")
    public void removerDispositivo(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                   @RequestParam String token) {
        service.removerDispositivo(UsuarioLogado.id(jwt), token);
    }

    @GetMapping("/lembretes")
    @Operation(summary = "Lista os lembretes de treino")
    public List<LembreteResponse> listarLembretes(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.listarLembretes(UsuarioLogado.id(jwt));
    }

    @PostMapping("/lembretes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um lembrete semanal", description = "Ex.: MONDAY às 18:30 em America/Sao_Paulo.")
    @ApiResponse(responseCode = "409", description = "Já existe lembrete nesse dia e horário")
    @ApiResponse(responseCode = "422", description = "Fuso horário desconhecido")
    public LembreteResponse criarLembrete(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                          @Valid @RequestBody LembreteRequest request) {
        return service.criarLembrete(UsuarioLogado.id(jwt), request);
    }

    @PutMapping("/lembretes/{id}")
    @Operation(summary = "Altera um lembrete (inclusive ativar/desativar)")
    public LembreteResponse atualizarLembrete(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                              @PathVariable UUID id, @Valid @RequestBody LembreteRequest request) {
        return service.atualizarLembrete(UsuarioLogado.id(jwt), id, request);
    }

    @DeleteMapping("/lembretes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um lembrete")
    public void excluirLembrete(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.excluirLembrete(UsuarioLogado.id(jwt), id);
    }

    @GetMapping("/preferencias")
    @Operation(summary = "Preferências de aviso", description = "Quem nunca alterou recebe os valores padrão.")
    public PreferenciaResponse preferencias(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.preferencias(UsuarioLogado.id(jwt));
    }

    @PutMapping("/preferencias")
    @Operation(summary = "Altera as preferências de aviso")
    public PreferenciaResponse alterarPreferencias(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                                   @Valid @RequestBody PreferenciaRequest request) {
        return service.alterarPreferencias(UsuarioLogado.id(jwt), request);
    }
}
