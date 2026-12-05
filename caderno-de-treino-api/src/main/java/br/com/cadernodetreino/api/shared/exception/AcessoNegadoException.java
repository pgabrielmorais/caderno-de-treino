package br.com.cadernodetreino.api.shared.exception;

/**
 * Vira HTTP 403: o recurso existe e o usuário pode vê-lo, mas não pode alterá-lo.
 * Ex.: tentar editar um exercício do catálogo global.
 * <p>
 * Para recursos de OUTRO usuário usamos 404 (RecursoNaoEncontradoException), para não revelar que existem.
 */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
