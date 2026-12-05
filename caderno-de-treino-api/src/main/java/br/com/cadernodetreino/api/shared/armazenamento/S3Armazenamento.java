package br.com.cadernodetreino.api.shared.armazenamento;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;
import java.time.Duration;

/** Implementação para AWS S3 e serviços compatíveis (MinIO, Cloudflare R2, DigitalOcean Spaces...). */
public class S3Armazenamento implements ArmazenamentoDeArquivos {

    private final String bucket;
    private final S3Client cliente;
    private final S3Presigner assinador;

    public S3Armazenamento(ArmazenamentoProperties p) {
        this.bucket = p.bucket();
        Region regiao = Region.of(p.regiao() == null || p.regiao().isBlank() ? "us-east-1" : p.regiao());
        // Sem chave configurada, usa a cadeia padrão da AWS (variáveis de ambiente, papel da máquina...)
        AwsCredentialsProvider credenciais = p.accessKey() == null || p.accessKey().isBlank()
                ? DefaultCredentialsProvider.builder().build()
                : StaticCredentialsProvider.create(AwsBasicCredentials.create(p.accessKey(), p.secretKey()));
        // "path style" (http://host/bucket/arquivo): exigido pelo MinIO
        S3Configuration config = S3Configuration.builder()
                .pathStyleAccessEnabled(p.endpoint() != null && !p.endpoint().isBlank())
                .build();

        var clienteBuilder = S3Client.builder().region(regiao).credentialsProvider(credenciais).serviceConfiguration(config);
        var assinadorBuilder = S3Presigner.builder().region(regiao).credentialsProvider(credenciais).serviceConfiguration(config);
        if (p.endpoint() != null && !p.endpoint().isBlank()) {
            clienteBuilder.endpointOverride(URI.create(p.endpoint()));
            assinadorBuilder.endpointOverride(URI.create(p.endpoint()));
        }
        this.cliente = clienteBuilder.build();
        this.assinador = assinadorBuilder.build();
    }

    @Override
    public URI urlParaEnvio(String chave, String contentType, Duration validade) {
        PutObjectRequest put = PutObjectRequest.builder().bucket(bucket).key(chave).contentType(contentType).build();
        return toUri(assinador.presignPutObject(r -> r.signatureDuration(validade).putObjectRequest(put)).url());
    }

    @Override
    public URI urlParaDownload(String chave, Duration validade) {
        GetObjectRequest get = GetObjectRequest.builder().bucket(bucket).key(chave).build();
        return toUri(assinador.presignGetObject(r -> r.signatureDuration(validade).getObjectRequest(get)).url());
    }

    @Override
    public void apagar(String chave) {
        cliente.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(chave).build());
    }

    private static URI toUri(java.net.URL url) {
        try {
            return url.toURI();
        } catch (java.net.URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
