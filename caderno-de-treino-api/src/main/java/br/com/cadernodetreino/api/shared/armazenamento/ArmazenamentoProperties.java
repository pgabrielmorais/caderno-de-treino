package br.com.cadernodetreino.api.shared.armazenamento;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração do storage S3/MinIO (app.armazenamento.*). Bucket vazio = armazenamento desligado.
 *
 * @param endpoint  vazio = AWS S3 de verdade; preenchido = outro serviço compatível (ex.: http://localhost:9000)
 * @param regiao    ex.: sa-east-1 (São Paulo). MinIO aceita qualquer valor
 */
@ConfigurationProperties("app.armazenamento")
public record ArmazenamentoProperties(
        String bucket,
        String endpoint,
        String regiao,
        String accessKey,
        String secretKey) {

    public boolean configurado() {
        return bucket != null && !bucket.isBlank();
    }
}
