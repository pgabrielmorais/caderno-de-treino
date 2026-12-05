CREATE TABLE usuario (
    id                  UUID PRIMARY KEY,
    nome                VARCHAR(100) NOT NULL,
    email               VARCHAR(255) NOT NULL,
    senha_hash          VARCHAR(255) NOT NULL,
    unidade_peso        VARCHAR(2)   NOT NULL DEFAULT 'KG',
    descanso_padrao_seg INTEGER      NOT NULL DEFAULT 90,
    criado_em           TIMESTAMPTZ  NOT NULL,
    atualizado_em       TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_unidade_peso CHECK (unidade_peso IN ('KG', 'LB')),
    CONSTRAINT ck_usuario_descanso CHECK (descanso_padrao_seg BETWEEN 0 AND 900)
);

-- Guardamos só o hash SHA-256 do refresh token: se o banco vazar, os tokens não podem ser usados.
CREATE TABLE refresh_token (
    id            UUID PRIMARY KEY,
    usuario_id    UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    token_hash    VARCHAR(64) NOT NULL,
    expira_em     TIMESTAMPTZ NOT NULL,
    revogado_em   TIMESTAMPTZ,
    criado_em     TIMESTAMPTZ NOT NULL,
    atualizado_em TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_token_usuario ON refresh_token (usuario_id);
