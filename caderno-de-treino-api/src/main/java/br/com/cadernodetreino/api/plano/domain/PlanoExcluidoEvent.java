package br.com.cadernodetreino.api.plano.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Evento: "um plano foi apagado". O módulo sincronizacao escuta e grava uma "lápide", para que o app
 * também apague o plano na próxima sincronização. O módulo plano não sabe disso.
 */
public record PlanoExcluidoEvent(UUID planoId, UUID usuarioId, Instant quando) {
}
