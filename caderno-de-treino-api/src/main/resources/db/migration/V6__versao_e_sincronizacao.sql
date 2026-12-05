-- Base para o app offline-first e para edição concorrente (site + app).

-- 1) Versão para concorrência otimista (@Version). Registros existentes começam na versão 0.
ALTER TABLE usuario             ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;
ALTER TABLE refresh_token       ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;
ALTER TABLE exercicio           ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;
ALTER TABLE plano_treino        ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;
ALTER TABLE divisao_treino      ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;
ALTER TABLE exercicio_prescrito ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;
ALTER TABLE sessao_treino       ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;
ALTER TABLE serie_executada     ADD COLUMN versao BIGINT NOT NULL DEFAULT 0;

-- 2) "Lápide" (tombstone) dos registros apagados: sem isto, o app nunca saberia que um plano ou
--    treino apagado no site deve sumir também do celular.
CREATE TABLE registro_excluido (
    id          UUID PRIMARY KEY,          -- o MESMO id do registro que foi apagado
    usuario_id  UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    tipo        VARCHAR(20) NOT NULL,
    excluido_em TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_registro_excluido_tipo CHECK (tipo IN ('PLANO', 'SESSAO'))
);
CREATE INDEX idx_registro_excluido_usuario ON registro_excluido (usuario_id, excluido_em);

-- 3) Índices para "o que mudou desde X" (GET /sync?desde=)
CREATE INDEX idx_plano_usuario_atualizado  ON plano_treino (usuario_id, atualizado_em);
CREATE INDEX idx_sessao_usuario_atualizado ON sessao_treino (usuario_id, atualizado_em);
CREATE INDEX idx_exercicio_atualizado      ON exercicio (atualizado_em);
