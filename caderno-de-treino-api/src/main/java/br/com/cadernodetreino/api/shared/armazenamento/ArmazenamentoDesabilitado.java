package br.com.cadernodetreino.api.shared.armazenamento;

import br.com.cadernodetreino.api.shared.exception.ServicoIndisponivelException;

import java.net.URI;
import java.time.Duration;

/** Usada quando app.armazenamento.bucket não está configurado: as rotas de foto respondem 503. */
public class ArmazenamentoDesabilitado implements ArmazenamentoDeArquivos {

    private static final String MENSAGEM = "O armazenamento de fotos não está configurado neste servidor.";

    @Override
    public URI urlParaEnvio(String chave, String contentType, Duration validade) {
        throw new ServicoIndisponivelException(MENSAGEM);
    }

    @Override
    public URI urlParaDownload(String chave, Duration validade) {
        throw new ServicoIndisponivelException(MENSAGEM);
    }

    @Override
    public void apagar(String chave) {
        // nada a apagar: nenhum arquivo pode ter sido enviado
    }
}
