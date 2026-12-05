package br.com.cadernodetreino.api.auth.api.dto;

import br.com.cadernodetreino.api.auth.application.TokensEmitidos;

public record TokenResponse(String accessToken, String tokenType, long expiresIn, String refreshToken) {

    public static TokenResponse de(TokensEmitidos tokens) {
        return new TokenResponse(tokens.accessToken(), "Bearer", tokens.expiraEmSegundos(), tokens.refreshToken());
    }
}
