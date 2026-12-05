package br.com.cadernodetreino.api.shared.exception;

/** Vira HTTP 503: um serviço externo necessário (ex.: armazenamento de fotos) não está configurado. */
public class ServicoIndisponivelException extends RuntimeException {

    public ServicoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
