package br.com.cadernodetreino.api.sessao.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Evento de domínio: "um treino acabou de ser finalizado".
 * <p>
 * O módulo sessao publica e não sabe quem escuta. Os próximos módulos (progressao para sugerir a
 * carga, estatistica para atualizar recordes) vão reagir com
 * {@code @TransactionalEventListener(phase = AFTER_COMMIT)}, sem que este módulo precise mudar.
 * Hoje ainda ninguém escuta.
 */
public record SessaoFinalizadaEvent(UUID sessaoId, UUID usuarioId, UUID divisaoId, Instant inicio, Instant fim) {
}
