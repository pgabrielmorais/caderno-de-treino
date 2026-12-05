package br.com.cadernodetreino.api.auth.api;

import br.com.cadernodetreino.api.auth.api.dto.AlterarSenhaRequest;
import br.com.cadernodetreino.api.auth.api.dto.EsqueciSenhaRequest;
import br.com.cadernodetreino.api.auth.api.dto.ExcluirContaRequest;
import br.com.cadernodetreino.api.auth.api.dto.RedefinirSenhaRequest;
import br.com.cadernodetreino.api.auth.application.ContaService;
import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Tag(name = "Conta", description = "Esqueci a senha, troca de senha e exclusão de conta")
public class ContaController {

    private final ContaService service;

    @PostMapping("/auth/esqueci-senha")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @SecurityRequirements
    @Operation(summary = "Envia o link de redefinição por e-mail",
            description = "Sempre responde 202, exista ou não a conta (para não revelar quais e-mails são cadastrados).")
    public void esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest request) {
        service.solicitarRedefinicao(request.email());
    }

    @PostMapping("/auth/redefinir-senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirements
    @Operation(summary = "Cria a senha nova com o token do link", description = "Encerra todas as sessões abertas.")
    @ApiResponse(responseCode = "422", description = "Link inválido, expirado ou já usado")
    public void redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {
        service.redefinirSenha(request.token(), request.novaSenha());
    }

    @PutMapping("/usuarios/me/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Troca a senha", description = "Encerra as sessões abertas: faça login de novo depois.")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
    @ApiResponse(responseCode = "422", description = "Senha atual incorreta")
    public void alterarSenha(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                             @Valid @RequestBody AlterarSenhaRequest request) {
        service.alterarSenha(UsuarioLogado.id(jwt), request.senhaAtual(), request.novaSenha());
    }

    @DeleteMapping("/usuarios/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui a conta e TODOS os dados", description = "Irreversível. Pede a senha no corpo da requisição.")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
    @ApiResponse(responseCode = "422", description = "Senha incorreta")
    public void excluirConta(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                             @Valid @RequestBody ExcluirContaRequest request) {
        service.excluirConta(UsuarioLogado.id(jwt), request.senha());
    }
}
