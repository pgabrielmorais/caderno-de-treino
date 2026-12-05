package br.com.cadernodetreino.api.sessao.domain;

import java.time.Instant;
import java.util.UUID;

/** Evento: "um treino foi apagado" (o módulo sincronizacao grava a lápide para o app apagar também). */
public record SessaoExcluidaEvent(UUID sessaoId, UUID usuarioId, Instant quando) {
}
