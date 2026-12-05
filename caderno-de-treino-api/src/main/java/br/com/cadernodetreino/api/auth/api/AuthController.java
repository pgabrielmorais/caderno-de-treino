package br.com.cadernodetreino.api.auth.api;

import br.com.cadernodetreino.api.auth.api.dto.LoginRequest;
import br.com.cadernodetreino.api.auth.api.dto.RefreshRequest;
import br.com.cadernodetreino.api.auth.api.dto.RegistrarRequest;
import br.com.cadernodetreino.api.auth.api.dto.TokenResponse;
import br.com.cadernodetreino.api.auth.application.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
// Swagger: agrupa as rotas sob "Autenticação"
@Tag(name = "Autenticação", description = "Cadastro, login e renovação de tokens")
// Swagger: @SecurityRequirements vazio = estas rotas NÃO exigem token (sem cadeado na tela).
// Espelha o permitAll() de /api/v1/auth/** no SecurityConfig.
@SecurityRequirements
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma conta", description = "Cria o usuário e já devolve os tokens, sem precisar de login.")
    @ApiResponse(responseCode = "201", description = "Conta criada")
    @ApiResponse(responseCode = "400", description = "Campos inválidos (detalhes em 'erros')")
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")
    public TokenResponse registrar(@Valid @RequestBody RegistrarRequest request) {
        return TokenResponse.de(authService.registrar(request.nome(), request.email(), request.senha()));
    }

    @PostMapping("/login")
    @Operation(summary = "Faz login", description = "Troca e-mail e senha por um access token (15 min) e um refresh token (30 dias).")
    @ApiResponse(responseCode = "200", description = "Login feito")
    @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos")
    @ApiResponse(responseCode = "429", description = "Muitas tentativas erradas; veja o cabeçalho Retry-After")
    public TokenResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        // getRemoteAddr já considera X-Forwarded-For quando server.forward-headers-strategy está ligado (prod)
        return TokenResponse.de(authService.login(request.email(), request.senha(), http.getRemoteAddr()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renova os tokens",
            description = "Troca um refresh token válido por um par novo. O refresh token usado deixa de valer. "
                    + "Reusar um refresh token antigo encerra todas as sessões do usuário.")
    @ApiResponse(responseCode = "200", description = "Tokens renovados")
    @ApiResponse(responseCode = "401", description = "Refresh token inválido, expirado ou já usado")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return TokenResponse.de(authService.renovar(request.refreshToken()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Faz logout", description = "Invalida o refresh token informado.")
    @ApiResponse(responseCode = "204", description = "Logout feito (também responde 204 se o token não existir)")
    public void logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
    }
}
