package br.com.cadernodetreino.api.usuario.domain;

import java.util.UUID;

/**
 * Publicado ANTES de apagar a linha do usuário, dentro da mesma transação. Os módulos que guardam
 * coisas FORA do banco (ex.: fotos no storage) ouvem este evento para limpar a parte deles; as
 * linhas no banco somem sozinhas pelo ON DELETE CASCADE.
 */
public record UsuarioExcluidoEvent(UUID usuarioId) {
}
