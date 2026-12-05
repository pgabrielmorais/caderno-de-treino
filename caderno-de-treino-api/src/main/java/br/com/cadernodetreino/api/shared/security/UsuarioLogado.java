package br.com.cadernodetreino.api.shared.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

/**
 * Extrai o id do usuário (claim "sub") do JWT da requisição.
 */
public final class UsuarioLogado {

    private UsuarioLogado() {
    }

    public static UUID id(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
