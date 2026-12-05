package br.com.cadernodetreino.api.shared.exception;

/** Vira HTTP 401 (credenciais ou refresh token inválidos). */
public class NaoAutenticadoException extends RuntimeException {

    public NaoAutenticadoException(String mensagem) {
        super(mensagem);
    }
}
