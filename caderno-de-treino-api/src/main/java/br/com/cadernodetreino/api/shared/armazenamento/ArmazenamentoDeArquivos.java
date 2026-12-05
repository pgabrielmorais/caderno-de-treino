package br.com.cadernodetreino.api.shared.armazenamento;

import java.net.URI;
import java.time.Duration;

/**
 * Onde ficam as fotos (e futuros arquivos). A API NUNCA recebe os bytes da imagem: ela gera uma
 * <b>URL pré-assinada</b>, uma URL temporária que autoriza UMA operação (enviar ou baixar UM arquivo)
 * por alguns minutos. O app manda a foto direto para o storage, o que poupa banda e memória da API.
 * <p>
 * É uma interface (padrão Strategy): em produção, S3; no desenvolvimento, MinIO (que fala o mesmo
 * protocolo); sem configuração, uma implementação que recusa com 503.
 */
public interface ArmazenamentoDeArquivos {

    /** URL para o app fazer PUT do arquivo, com o Content-Type informado. */
    URI urlParaEnvio(String chave, String contentType, Duration validade);

    /** URL para o app/site baixar (exibir) o arquivo. */
    URI urlParaDownload(String chave, Duration validade);

    void apagar(String chave);
}
