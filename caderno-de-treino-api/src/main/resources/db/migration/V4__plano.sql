-- Módulo plano: o que o usuário PRETENDE fazer.
-- plano_treino 1─N divisao_treino 1─N exercicio_prescrito

CREATE TABLE plano_treino (
    id                 UUID PRIMARY KEY,
    usuario_id         UUID          NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    nome               VARCHAR(100)  NOT NULL,
    objetivo           VARCHAR(20)   NOT NULL,
    descricao          VARCHAR(1000),
    ativo              BOOLEAN       NOT NULL DEFAULT FALSE,
    data_inicio        DATE,
    data_fim           DATE,
    semanas_ate_deload INTEGER,
    criado_em          TIMESTAMPTZ   NOT NULL,
    atualizado_em      TIMESTAMPTZ   NOT NULL,
    CONSTRAINT ck_plano_objetivo CHECK (objetivo IN
        ('HIPERTROFIA', 'FORCA', 'RESISTENCIA', 'EMAGRECIMENTO', 'CONDICIONAMENTO')),
    CONSTRAINT ck_plano_datas CHECK (data_fim IS NULL OR data_inicio IS NULL OR data_fim >= data_inicio),
    CONSTRAINT ck_plano_deload CHECK (semanas_ate_deload IS NULL OR semanas_ate_deload BETWEEN 2 AND 16)
);

CREATE INDEX idx_plano_usuario ON plano_treino (usuario_id);
-- No máximo um plano ativo por usuário (índice único parcial)
CREATE UNIQUE INDEX uk_plano_ativo_por_usuario ON plano_treino (usuario_id) WHERE ativo;

CREATE TABLE divisao_treino (
    id            UUID PRIMARY KEY,
    plano_id      UUID        NOT NULL REFERENCES plano_treino (id) ON DELETE CASCADE,
    nome          VARCHAR(60) NOT NULL,
    ordem         INTEGER     NOT NULL,
    -- Dias ISO-8601 separados por vírgula: 1 = segunda ... 7 = domingo. Ex.: '1,3,5'. Vazio = sem dia fixo.
    dias_semana   VARCHAR(13) NOT NULL DEFAULT '',
    criado_em     TIMESTAMPTZ NOT NULL,
    atualizado_em TIMESTAMPTZ NOT NULL,
    -- DEFERRABLE INITIALLY DEFERRED: a unicidade só é conferida no COMMIT, o que permite trocar
    -- a ordem de A e B dentro da mesma transação sem conflito no meio do caminho.
    CONSTRAINT uk_divisao_ordem UNIQUE (plano_id, ordem) DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT ck_divisao_ordem CHECK (ordem >= 1),
    CONSTRAINT ck_divisao_dias CHECK (dias_semana ~ '^([1-7](,[1-7])*)?$')
);

CREATE TABLE exercicio_prescrito (
    id              UUID PRIMARY KEY,
    divisao_id      UUID          NOT NULL REFERENCES divisao_treino (id) ON DELETE CASCADE,
    exercicio_id    UUID          NOT NULL REFERENCES exercicio (id),
    ordem           INTEGER       NOT NULL,
    grupo_conjugado INTEGER,
    series          INTEGER       NOT NULL,
    reps_min        INTEGER       NOT NULL,
    reps_max        INTEGER       NOT NULL,
    carga_kg        NUMERIC(6, 2),
    descanso_seg    INTEGER       NOT NULL,
    rir_alvo        INTEGER,
    metodo          VARCHAR(20)   NOT NULL DEFAULT 'NORMAL',
    incremento_kg   NUMERIC(5, 2) NOT NULL DEFAULT 2.5,
    observacao      VARCHAR(500),
    criado_em       TIMESTAMPTZ   NOT NULL,
    atualizado_em   TIMESTAMPTZ   NOT NULL,
    CONSTRAINT uk_prescrito_ordem UNIQUE (divisao_id, ordem) DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT ck_prescrito_ordem CHECK (ordem >= 1),
    CONSTRAINT ck_prescrito_conjugado CHECK (grupo_conjugado IS NULL OR grupo_conjugado >= 1),
    CONSTRAINT ck_prescrito_series CHECK (series BETWEEN 1 AND 20),
    CONSTRAINT ck_prescrito_reps CHECK (reps_min BETWEEN 1 AND 100 AND reps_max BETWEEN reps_min AND 100),
    CONSTRAINT ck_prescrito_carga CHECK (carga_kg IS NULL OR carga_kg >= 0),
    CONSTRAINT ck_prescrito_descanso CHECK (descanso_seg BETWEEN 0 AND 900),
    CONSTRAINT ck_prescrito_rir CHECK (rir_alvo IS NULL OR rir_alvo BETWEEN 0 AND 10),
    CONSTRAINT ck_prescrito_metodo CHECK (metodo IN
        ('NORMAL', 'DROP_SET', 'REST_PAUSE', 'PIRAMIDE', 'CLUSTER', 'ATE_FALHA')),
    CONSTRAINT ck_prescrito_incremento CHECK (incremento_kg > 0)
);

CREATE INDEX idx_prescrito_exercicio ON exercicio_prescrito (exercicio_id);
