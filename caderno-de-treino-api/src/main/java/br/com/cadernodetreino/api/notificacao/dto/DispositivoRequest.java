package br.com.cadernodetreino.api.notificacao.dto;

import br.com.cadernodetreino.api.notificacao.domain.Plataforma;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param token o token de push que o Firebase entrega ao app (ou ao navegador, no caso WEB) */
public record DispositivoRequest(
        @NotBlank @Size(max = 512) String token,
        @NotNull Plataforma plataforma) {
}
