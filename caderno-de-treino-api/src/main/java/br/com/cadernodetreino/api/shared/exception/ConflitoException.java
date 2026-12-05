package br.com.cadernodetreino.api.shared.exception;

/** Vira HTTP 409 (ex.: e-mail já cadastrado). */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
