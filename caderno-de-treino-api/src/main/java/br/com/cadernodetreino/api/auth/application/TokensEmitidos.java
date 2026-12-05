package br.com.cadernodetreino.api.auth.application;

/**
 * Resultado de login, cadastro ou renovação.
 *
 * @param accessToken      JWT para o header Authorization
 * @param expiraEmSegundos validade do access token
 * @param refreshToken     token opaco para pedir um novo access token
 */
public record TokensEmitidos(String accessToken, long expiraEmSegundos, String refreshToken) {
}
