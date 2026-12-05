-- Módulo notificacao: aparelhos que recebem push, lembretes e preferências.

CREATE TABLE dispositivo_push (
    id            UUID PRIMARY KEY,
    usuario_id    UUID         NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    token         VARCHAR(512) NOT NULL,
    plataforma    VARCHAR(10)  NOT NULL,
    ultimo_uso_em TIMESTAMPTZ  NOT NULL,
    versao        BIGINT       NOT NULL DEFAULT 0,
    criado_em     TIMESTAMPTZ  NOT NULL,
    atualizado_em TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_dispositivo_token UNIQUE (token),
    CONSTRAINT ck_dispositivo_plataforma CHECK (plataforma IN ('ANDROID', 'IOS', 'WEB'))
);
CREATE INDEX idx_dispositivo_usuario ON dispositivo_push (usuario_id);

CREATE TABLE lembrete (
    id              UUID PRIMARY KEY,
    usuario_id      UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    dia_semana      INTEGER     NOT NULL,
    horario         TIME        NOT NULL,
    fuso_horario    VARCHAR(50) NOT NULL DEFAULT 'America/Sao_Paulo',
    ativo           BOOLEAN     NOT NULL DEFAULT TRUE,
    ultimo_envio_em TIMESTAMPTZ,
    versao          BIGINT      NOT NULL DEFAULT 0,
    criado_em       TIMESTAMPTZ NOT NULL,
    atualizado_em   TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_lembrete UNIQUE (usuario_id, dia_semana, horario),
    CONSTRAINT ck_lembrete_dia CHECK (dia_semana BETWEEN 1 AND 7)
);
-- O agendador busca "lembretes ativos" a cada minuto
CREATE INDEX idx_lembrete_ativo ON lembrete (dia_semana) WHERE ativo;

-- Uma linha por usuário (criada na primeira alteração; sem linha = valores padrão)
CREATE TABLE preferencia_notificacao (
    usuario_id                  UUID PRIMARY KEY REFERENCES usuario (id) ON DELETE CASCADE,
    avisar_inatividade          BOOLEAN     NOT NULL DEFAULT TRUE,
    dias_inatividade            INTEGER     NOT NULL DEFAULT 3,
    ultimo_aviso_inatividade_em TIMESTAMPTZ,
    CONSTRAINT ck_preferencia_dias CHECK (dias_inatividade BETWEEN 2 AND 30)
);
