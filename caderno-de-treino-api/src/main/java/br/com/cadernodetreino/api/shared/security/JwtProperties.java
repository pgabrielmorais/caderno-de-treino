package br.com.cadernodetreino.api.shared.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuração dos tokens.
 *
 * @param issuer             valor da claim "iss"
 * @param accessTokenTtl     validade do access token (JWT)
 * @param refreshTokenTtl    validade do refresh token
 * @param publicKeyLocation  PEM da chave pública RSA (ex.: file:/etc/caderno/public.pem). Vazio = gera em memória.
 * @param privateKeyLocation PEM da chave privada RSA (PKCS#8). Vazio = gera em memória.
 */
@ConfigurationProperties("app.jwt")
public record JwtProperties(
        String issuer,
        Duration accessTokenTtl,
        Duration refreshTokenTtl,
        String publicKeyLocation,
        String privateKeyLocation) {

    public JwtProperties {
        if (issuer == null || issuer.isBlank()) {
            issuer = "caderno-de-treino-api";
        }
        if (accessTokenTtl == null) {
            accessTokenTtl = Duration.ofMinutes(15);
        }
        if (refreshTokenTtl == null) {
            refreshTokenTtl = Duration.ofDays(30);
        }
    }
}
