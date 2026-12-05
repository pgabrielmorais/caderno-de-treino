package br.com.cadernodetreino.api.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Liga o suporte a @Scheduled (tarefas periódicas) na aplicação. */
@Configuration
@EnableScheduling
class AgendamentoConfig {
}
