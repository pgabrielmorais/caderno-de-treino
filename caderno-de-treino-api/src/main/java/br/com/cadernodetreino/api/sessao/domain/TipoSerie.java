package br.com.cadernodetreino.api.sessao.domain;

/**
 * AQUECIMENTO não conta para volume nem para recordes.
 * DROP = série feita logo após reduzir a carga; FALHA = levada até não conseguir mais repetições.
 */
public enum TipoSerie {
    AQUECIMENTO,
    TRABALHO,
    DROP,
    FALHA
}
