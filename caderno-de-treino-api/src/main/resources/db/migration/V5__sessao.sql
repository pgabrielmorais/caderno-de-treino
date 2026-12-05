-- Módulo sessao: o que o usuário REALMENTE fez.
-- sessao_treino 1─N serie_executada

CREATE TABLE sessao_treino (
    id            UUID PRIMARY KEY,
    usuario_id    UUID          NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    -- SET NULL: apagar o plano não apaga o histórico; a sessão só perde o vínculo
    divisao_id    UUID          REFERENCES divisao_treino (id) ON DELETE SET NULL,
    nome          VARCHAR(100)  NOT NULL,
    inicio        TIMESTAMPTZ   NOT NULL,
    fim           TIMESTAMPTZ,
    rpe_sessao    INTEGER,
    deload        BOOLEAN       NOT NULL DEFAULT FALSE,
    observacao    VARCHAR(1000),
    criado_em     TIMESTAMPTZ   NOT NULL,
    atualizado_em TIMESTAMPTZ   NOT NULL,
    CONSTRAINT ck_sessao_periodo CHECK (fim IS NULL OR fim >= inicio),
    CONSTRAINT ck_sessao_rpe CHECK (rpe_sessao IS NULL OR rpe_sessao BETWEEN 1 AND 10)
);

CREATE INDEX idx_sessao_usuario_inicio ON sessao_treino (usuario_id, inicio DESC);
CREATE INDEX idx_sessao_divisao ON sessao_treino (divisao_id);
-- No máximo um treino em andamento (fim nulo) por usuário
CREATE UNIQUE INDEX uk_sessao_aberta_por_usuario ON sessao_treino (usuario_id) WHERE fim IS NULL;

CREATE TABLE serie_executada (
    id                     UUID PRIMARY KEY,
    sessao_id              UUID          NOT NULL REFERENCES sessao_treino (id) ON DELETE CASCADE,
    exercicio_id           UUID          NOT NULL REFERENCES exercicio (id),
    exercicio_prescrito_id UUID          REFERENCES exercicio_prescrito (id) ON DELETE SET NULL,
    numero                 INTEGER       NOT NULL,
    tipo                   VARCHAR(12)   NOT NULL DEFAULT 'TRABALHO',
    reps                   INTEGER       NOT NULL,
    carga_kg               NUMERIC(6, 2) NOT NULL DEFAULT 0,
    rir                    INTEGER,
    descanso_real_seg      INTEGER,
    concluida_em           TIMESTAMPTZ   NOT NULL,
    criado_em              TIMESTAMPTZ   NOT NULL,
    atualizado_em          TIMESTAMPTZ   NOT NULL,
    CONSTRAINT uk_serie_numero UNIQUE (sessao_id, exercicio_id, numero),
    CONSTRAINT ck_serie_numero CHECK (numero >= 1),
    CONSTRAINT ck_serie_tipo CHECK (tipo IN ('AQUECIMENTO', 'TRABALHO', 'DROP', 'FALHA')),
    CONSTRAINT ck_serie_reps CHECK (reps BETWEEN 0 AND 200),
    CONSTRAINT ck_serie_carga CHECK (carga_kg >= 0),
    CONSTRAINT ck_serie_rir CHECK (rir IS NULL OR rir BETWEEN 0 AND 10),
    CONSTRAINT ck_serie_descanso CHECK (descanso_real_seg IS NULL OR descanso_real_seg >= 0)
);

-- "Evolução do exercício X" e "o que fiz da última vez"
CREATE INDEX idx_serie_exercicio_data ON serie_executada (exercicio_id, concluida_em DESC);
CREATE INDEX idx_serie_prescrito ON serie_executada (exercicio_prescrito_id);
