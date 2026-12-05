package br.com.cadernodetreino.api.usuario.api;

import br.com.cadernodetreino.api.shared.security.UsuarioLogado;
import br.com.cadernodetreino.api.usuario.api.dto.AtualizarUsuarioRequest;
import br.com.cadernodetreino.api.usuario.api.dto.UsuarioResponse;
import br.com.cadernodetreino.api.usuario.application.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/usuarios")
// Sem @SecurityRequirements aqui: vale o padrão do OpenApiConfig (exige token, com cadeado na tela)
@Tag(name = "Usuário", description = "Perfil e preferências de quem está logado")
@ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    @Operation(summary = "Mostra o perfil do usuário logado")
    @ApiResponse(responseCode = "200", description = "Perfil")
    // @Parameter(hidden = true): o Jwt vem do header Authorization, não é um parâmetro que
    // o cliente preenche, então não deve aparecer como campo no Swagger.
    public UsuarioResponse me(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return UsuarioResponse.de(usuarioService.buscarPorId(UsuarioLogado.id(jwt)));
    }

    @PatchMapping("/me")
    @Operation(summary = "Atualiza o perfil", description = "Só os campos enviados são alterados.")
    @ApiResponse(responseCode = "200", description = "Perfil atualizado")
    @ApiResponse(responseCode = "400", description = "Campos inválidos (detalhes em 'erros')")
    public UsuarioResponse atualizar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody AtualizarUsuarioRequest request) {
        return UsuarioResponse.de(usuarioService.atualizarPerfil(
                UsuarioLogado.id(jwt), request.nome(), request.unidadePeso(), request.descansoPadraoSeg()));
    }
}
