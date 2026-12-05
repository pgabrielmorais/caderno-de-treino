package br.com.cadernodetreino.api.estatistica.domain;

/**
 * CARGA_MAXIMA    maior carga levantada numa série (kg)
 * UM_RM_ESTIMADO  maior 1RM estimado pela fórmula de Epley (kg), só para séries de até 12 reps
 * VOLUME_SERIE    maior carga × reps numa série (kg)
 * REPS_MAXIMAS    mais repetições numa série SEM carga (barra fixa, flexão...)
 */
public enum TipoRecorde {
    CARGA_MAXIMA,
    UM_RM_ESTIMADO,
    VOLUME_SERIE,
    REPS_MAXIMAS
}
