-- Módulo corpo: peso, medidas e fotos de progresso.

CREATE TABLE medida_corporal (
    id             UUID PRIMARY KEY,
    usuario_id     UUID          NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    data           DATE          NOT NULL,
    peso_kg        NUMERIC(5, 2),
    gordura_pct    NUMERIC(4, 1),
    -- Circunferências em cm. Colunas fixas (e não um JSON) para validar e fazer gráfico facilmente.
    cintura_cm     NUMERIC(5, 1),
    quadril_cm     NUMERIC(5, 1),
    peito_cm       NUMERIC(5, 1),
    braco_cm       NUMERIC(5, 1),
    coxa_cm        NUMERIC(5, 1),
    panturrilha_cm NUMERIC(5, 1),
    observacao     VARCHAR(500),
    versao         BIGINT        NOT NULL DEFAULT 0,
    criado_em      TIMESTAMPTZ   NOT NULL,
    atualizado_em  TIMESTAMPTZ   NOT NULL,
    -- Uma medição por dia: registrar de novo no mesmo dia atualiza a existente
    CONSTRAINT uk_medida_dia UNIQUE (usuario_id, data),
    CONSTRAINT ck_medida_peso CHECK (peso_kg IS NULL OR peso_kg BETWEEN 20 AND 400),
    CONSTRAINT ck_medida_gordura CHECK (gordura_pct IS NULL OR gordura_pct BETWEEN 2 AND 70)
);

CREATE TABLE foto_progresso (
    id            UUID PRIMARY KEY,
    usuario_id    UUID         NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    data          DATE         NOT NULL,
    angulo        VARCHAR(10)  NOT NULL,
    content_type  VARCHAR(30)  NOT NULL,
    chave_storage VARCHAR(255) NOT NULL,
    versao        BIGINT       NOT NULL DEFAULT 0,
    criado_em     TIMESTAMPTZ  NOT NULL,
    atualizado_em TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_foto_chave UNIQUE (chave_storage),
    CONSTRAINT ck_foto_angulo CHECK (angulo IN ('FRENTE', 'LADO', 'COSTAS', 'OUTRO'))
);
CREATE INDEX idx_foto_usuario_data ON foto_progresso (usuario_id, data DESC);
