package br.com.cadernodetreino.api.auth.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** @param token o valor que veio no link do e-mail */
public record RedefinirSenhaRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 8, max = 72) String novaSenha) {
}
