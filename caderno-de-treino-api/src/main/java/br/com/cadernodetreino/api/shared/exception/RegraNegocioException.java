package br.com.cadernodetreino.api.shared.exception;

/**
 * Vira HTTP 422 (Unprocessable Content): o JSON é válido, mas a operação fere uma regra do negócio.
 * Ex.: finalizar um treino sem nenhuma série, ou usar um exercício que não existe.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
