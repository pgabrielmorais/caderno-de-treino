package br.com.cadernodetreino.api.shared.armazenamento;

import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Escolhe a implementação de armazenamento conforme a configuração (padrão Strategy + Factory). */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ArmazenamentoProperties.class)
public class ArmazenamentoConfig {

    @Bean
    ArmazenamentoDeArquivos armazenamentoDeArquivos(ArmazenamentoProperties properties) {
        if (!properties.configurado()) {
            LoggerFactory.getLogger(ArmazenamentoConfig.class)
                    .info("Armazenamento de fotos desligado (app.armazenamento.bucket vazio).");
            return new ArmazenamentoDesabilitado();
        }
        return new S3Armazenamento(properties);
    }
}
