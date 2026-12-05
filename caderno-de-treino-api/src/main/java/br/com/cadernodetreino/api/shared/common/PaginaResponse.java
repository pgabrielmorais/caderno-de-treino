package br.com.cadernodetreino.api.shared.common;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Formato padrão das listas paginadas da API.
 * <p>
 * Por que não devolver o {@code Page} do Spring Data direto? O JSON dele expõe detalhes internos
 * (pageable, sort, offset...) que podem mudar entre versões do Spring. Este record é o contrato
 * estável que o web e o app consomem.
 *
 * @param conteudo        itens da página atual
 * @param pagina          número da página (começa em 0)
 * @param tamanho         itens por página
 * @param totalElementos  total de itens em todas as páginas
 * @param totalPaginas    quantidade de páginas
 */
public record PaginaResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas) {

    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(
                page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
