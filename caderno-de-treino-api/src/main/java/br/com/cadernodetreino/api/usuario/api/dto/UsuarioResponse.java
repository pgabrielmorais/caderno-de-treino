package br.com.cadernodetreino.api.usuario.api.dto;

import br.com.cadernodetreino.api.usuario.domain.UnidadePeso;
import br.com.cadernodetreino.api.usuario.domain.Usuario;

import java.time.Instant;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nome,
        String email,
        UnidadePeso unidadePeso,
        int descansoPadraoSeg,
        Instant criadoEm) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getUnidadePeso(),
                usuario.getDescansoPadraoSeg(),
                usuario.getCriadoEm());
    }
}
