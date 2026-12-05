-- Tokens de "esqueci minha senha". Como no refresh_token, guardamos só o HASH (SHA-256):
-- quem ler o banco não consegue usar o link.
CREATE TABLE token_redefinicao_senha (
    id         UUID PRIMARY KEY,
    usuario_id UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL,
    expira_em  TIMESTAMPTZ NOT NULL,
    usado_em   TIMESTAMPTZ,
    criado_em  TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_token_redefinicao_hash UNIQUE (token_hash)
);
CREATE INDEX idx_token_redefinicao_usuario ON token_redefinicao_senha (usuario_id);
