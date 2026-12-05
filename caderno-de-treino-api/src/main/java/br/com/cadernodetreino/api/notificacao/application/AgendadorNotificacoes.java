package br.com.cadernodetreino.api.notificacao.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Tarefas periódicas. Só existe se app.notificacao.agendador-habilitado=true (padrão), o que permite
 * desligar nos testes ou rodar os jobs em apenas uma instância quando houver várias.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notificacao.agendador-habilitado", havingValue = "true", matchIfMissing = true)
class AgendadorNotificacoes {

    private final NotificacaoService service;

    /** No segundo 0 de cada minuto (cron do Spring: seg min hora dia mês dia-da-semana). */
    @Scheduled(cron = "0 * * * * *")
    void lembretes() {
        try {
            int enviados = service.dispararLembretes();
            if (enviados > 0) {
                log.info("Lembretes enviados: {}", enviados);
            }
        } catch (RuntimeException e) {
            log.error("Falha ao disparar lembretes", e);
        }
    }

    /** Padrão: todo dia às 12:00 UTC (9:00 em Brasília). */
    @Scheduled(cron = "${app.notificacao.inatividade-cron:0 0 12 * * *}")
    void inatividade() {
        try {
            log.info("Avisos de inatividade enviados: {}", service.avisarInatividade());
        } catch (RuntimeException e) {
            log.error("Falha ao avisar inatividade", e);
        }
    }
}
