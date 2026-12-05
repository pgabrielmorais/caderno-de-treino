-- Módulos progressao (sugestão de carga) e estatistica (recordes pessoais).

-- Sugestão VIGENTE para cada exercício do plano: cada treino finalizado sobrescreve a anterior.
CREATE TABLE sugestao_carga (
    id                     UUID PRIMARY KEY,
    usuario_id             UUID          NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    exercicio_prescrito_id UUID          NOT NULL REFERENCES exercicio_prescrito (id) ON DELETE CASCADE,
    sessao_origem_id       UUID          REFERENCES sessao_treino (id) ON DELETE SET NULL,
    carga_kg               NUMERIC(6, 2) NOT NULL,
    reps_alvo              INTEGER       NOT NULL,
    acao                   VARCHAR(10)   NOT NULL,
    motivo                 VARCHAR(255)  NOT NULL,
    falhas_consecutivas    INTEGER       NOT NULL DEFAULT 0,
    versao                 BIGINT        NOT NULL DEFAULT 0,
    criado_em              TIMESTAMPTZ   NOT NULL,
    atualizado_em          TIMESTAMPTZ   NOT NULL,
    CONSTRAINT uk_sugestao_prescrito UNIQUE (exercicio_prescrito_id),
    CONSTRAINT ck_sugestao_acao CHECK (acao IN ('AUMENTAR', 'MANTER', 'REDUZIR')),
    CONSTRAINT ck_sugestao_carga CHECK (carga_kg >= 0),
    CONSTRAINT ck_sugestao_reps CHECK (reps_alvo >= 1),
    CONSTRAINT ck_sugestao_falhas CHECK (falhas_consecutivas >= 0)
);
CREATE INDEX idx_sugestao_usuario ON sugestao_carga (usuario_id);

-- Histórico de recordes: cada recorde batido gera uma linha. O recorde atual é o maior valor.
CREATE TABLE recorde_pessoal (
    id            UUID PRIMARY KEY,
    usuario_id    UUID          NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    exercicio_id  UUID          NOT NULL REFERENCES exercicio (id),
    -- CASCADE: apagar o treino apaga os recordes que ele gerou (o recorde anterior volta a valer)
    sessao_id     UUID          NOT NULL REFERENCES sessao_treino (id) ON DELETE CASCADE,
    serie_id      UUID          REFERENCES serie_executada (id) ON DELETE SET NULL,
    tipo          VARCHAR(20)   NOT NULL,
    valor         NUMERIC(8, 2) NOT NULL,
    alcancado_em  TIMESTAMPTZ   NOT NULL,
    versao        BIGINT        NOT NULL DEFAULT 0,
    criado_em     TIMESTAMPTZ   NOT NULL,
    atualizado_em TIMESTAMPTZ   NOT NULL,
    CONSTRAINT ck_recorde_tipo CHECK (tipo IN ('CARGA_MAXIMA', 'UM_RM_ESTIMADO', 'VOLUME_SERIE', 'REPS_MAXIMAS')),
    CONSTRAINT ck_recorde_valor CHECK (valor > 0)
);
CREATE INDEX idx_recorde_usuario_exercicio ON recorde_pessoal (usuario_id, exercicio_id, tipo, valor DESC);
CREATE INDEX idx_recorde_sessao ON recorde_pessoal (sessao_id);
