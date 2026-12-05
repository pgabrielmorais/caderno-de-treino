package br.com.cadernodetreino.api.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.util.Optional;

/**
 * Relógio único da aplicação (facilita testes) e auditoria JPA (criado_em / atualizado_em).
 */
@Configuration(proxyBeanMethods = false)
@EnableJpaAuditing(dateTimeProviderRef = "auditoriaDateTimeProvider")
public class TempoConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DateTimeProvider auditoriaDateTimeProvider(Clock clock) {
        return () -> Optional.of(clock.instant());
    }
}
