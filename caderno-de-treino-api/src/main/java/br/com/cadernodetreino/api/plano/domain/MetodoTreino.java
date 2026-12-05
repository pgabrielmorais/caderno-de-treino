package br.com.cadernodetreino.api.plano.domain;

/**
 * Técnica usada no exercício. Bi-set/tri-set não está aqui: é indicado pelo campo grupoConjugado
 * (exercícios com o mesmo número são feitos em sequência, sem descanso entre eles).
 */
public enum MetodoTreino {
    NORMAL,
    DROP_SET,
    REST_PAUSE,
    PIRAMIDE,
    CLUSTER,
    ATE_FALHA
}
