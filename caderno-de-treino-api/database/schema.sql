-- =====================================================================
-- Caderno de Treino · schema completo (PostgreSQL 15+)
-- ---------------------------------------------------------------------
-- Modelo de referência de TODAS as tabelas da API (espelha as migrations V1–V10).
--
-- A aplicação NÃO usa este arquivo: quem cria o banco dela é o Flyway
-- (src/main/resources/db/migration). Cada módulo, ao ser implementado,
-- ganha uma migration copiada da seção correspondente daqui.
--
-- Use este script para criar um banco avulso (estudo, DBeaver, testes
-- manuais). Não rode num banco já gerenciado pelo Flyway.
--
--   psql -h localhost -U myuser -d meu_banco_de_estudo -f database/schema.sql
--
-- Convenções
--   * PK: UUID gerado pela aplicação (o app também gera, quando offline)
--   * criado_em / atualizado_em em toda tabela de entidade (auditoria JPA)
--   * versao: contador do optimistic locking (@Version) nas entidades editáveis
--   * Datas/horas: TIMESTAMPTZ (sempre UTC). Pesos: NUMERIC, sempre em kg
--   * Enums: VARCHAR + CHECK (mais fácil de evoluir que ENUM nativo)
--   * Apagar o usuário apaga todos os dados dele (ON DELETE CASCADE)
-- =====================================================================

BEGIN;

-- =====================================================================
-- IDENTIDADE  (módulos auth / usuario)  → já existe em V1__usuario_e_auth.sql
-- =====================================================================

CREATE TABLE usuario (
    id                  UUID PRIMARY KEY,
    nome                VARCHAR(100) NOT NULL,
    email               VARCHAR(255) NOT NULL,
    senha_hash          VARCHAR(255) NOT NULL,
    unidade_peso        VARCHAR(2)   NOT NULL DEFAULT 'KG',
    descanso_padrao_seg INTEGER     NOT NULL DEFAULT 90,
    versao              BIGINT      NOT NULL DEFAULT 0,
    criado_em           TIMESTAMPTZ  NOT NULL,
    atualizado_em       TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_unidade_peso CHECK (unidade_peso IN ('KG', 'LB')),
    CONSTRAINT ck_usuario_descanso CHECK (descanso_padrao_seg BETWEEN 0 AND 900)
);
COMMENT ON COLUMN usuario.email IS 'Sempre em minúsculas (normalizado pela aplicação).';

CREATE TABLE refresh_token (
    id            UUID PRIMARY KEY,
    usuario_id    UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    token_hash    VARCHAR(64) NOT NULL,
    expira_em     TIMESTAMPTZ NOT NULL,
    revogado_em   TIMESTAMPTZ,
    versao        BIGINT      NOT NULL DEFAULT 0,
    criado_em     TIMESTAMPTZ NOT NULL,
    atualizado_em TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash)
);
COMMENT ON COLUMN refresh_token.token_hash IS 'SHA-256 do token. O token em si nunca é gravado.';

CREATE INDEX idx_refresh_token_usuario ON refresh_token (usuario_id);


-- =====================================================================
-- EXERCÍCIOS  (módulo exercicio)
-- =====================================================================

CREATE TABLE exercicio (
    id            UUID PRIMARY KEY,
    usuario_id    UUID         REFERENCES usuario (id) ON DELETE CASCADE,
    nome          VARCHAR(120) NOT NULL,
    equipamento   VARCHAR(20)  NOT NULL,
    tipo          VARCHAR(10)  NOT NULL,
    instrucoes    VARCHAR(2000),
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    versao        BIGINT      NOT NULL DEFAULT 0,
    criado_em     TIMESTAMPTZ  NOT NULL,
    atualizado_em TIMESTAMPTZ  NOT NULL,
    CONSTRAINT ck_exercicio_equipamento CHECK (equipamento IN
        ('BARRA', 'HALTER', 'MAQUINA', 'CABO', 'SMITH', 'PESO_CORPORAL', 'KETTLEBELL', 'ELASTICO', 'OUTRO')),
    CONSTRAINT ck_exercicio_tipo CHECK (tipo IN ('COMPOSTO', 'ISOLADO'))
);
COMMENT ON COLUMN exercicio.usuario_id IS 'NULL = catálogo global; preenchido = exercício criado pelo usuário.';
COMMENT ON COLUMN exercicio.ativo IS 'Exclusão lógica: exercício já usado em séries não pode ser apagado.';

-- Nome único dentro do catálogo global e dentro dos exercícios de cada usuário (sem diferenciar maiúsculas).
-- Parcial (WHERE ativo): um exercício desativado libera o nome para ser criado de novo.
CREATE UNIQUE INDEX uk_exercicio_nome
    ON exercicio (COALESCE(usuario_id, '00000000-0000-0000-0000-000000000000'::UUID), LOWER(nome))
    WHERE ativo;
CREATE INDEX idx_exercicio_usuario ON exercicio (usuario_id) WHERE usuario_id IS NOT NULL;

-- Um exercício trabalha vários músculos (ex.: supino = peito + tríceps + ombro).
-- É daqui que sai o "volume semanal por grupo muscular".
CREATE TABLE exercicio_grupo_muscular (
    exercicio_id   UUID        NOT NULL REFERENCES exercicio (id) ON DELETE CASCADE,
    grupo_muscular VARCHAR(20) NOT NULL,
    principal      BOOLEAN     NOT NULL,
    PRIMARY KEY (exercicio_id, grupo_muscular),
    CONSTRAINT ck_egm_grupo CHECK (grupo_muscular IN
        ('PEITO', 'COSTAS', 'OMBRO', 'TRAPEZIO', 'BICEPS', 'TRICEPS', 'ANTEBRACO', 'ABDOMEN',
         'LOMBAR', 'QUADRICEPS', 'POSTERIOR_COXA', 'GLUTEO', 'ADUTOR', 'PANTURRILHA'))
);
COMMENT ON COLUMN exercicio_grupo_muscular.principal IS 'TRUE = músculo alvo (conta 1 série); FALSE = secundário (conta 0,5).';

CREATE INDEX idx_egm_grupo ON exercicio_grupo_muscular (grupo_muscular);


-- =====================================================================
-- PLANEJAMENTO  (módulo plano)  · o que você PRETENDE fazer
-- plano_treino 1─N divisao_treino 1─N exercicio_prescrito
-- =====================================================================

CREATE TABLE plano_treino (
    id                 UUID PRIMARY KEY,
    usuario_id         UUID         NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    nome               VARCHAR(100) NOT NULL,
    objetivo           VARCHAR(20)  NOT NULL,
    descricao          VARCHAR(1000),
    ativo              BOOLEAN      NOT NULL DEFAULT FALSE,
    data_inicio        DATE,
    data_fim           DATE,
    semanas_ate_deload INTEGER,
    versao             BIGINT      NOT NULL DEFAULT 0,
    criado_em          TIMESTAMPTZ  NOT NULL,
    atualizado_em      TIMESTAMPTZ  NOT NULL,
    CONSTRAINT ck_plano_objetivo CHECK (objetivo IN
        ('HIPERTROFIA', 'FORCA', 'RESISTENCIA', 'EMAGRECIMENTO', 'CONDICIONAMENTO')),
    CONSTRAINT ck_plano_datas CHECK (data_fim IS NULL OR data_inicio IS NULL OR data_fim >= data_inicio),
    CONSTRAINT ck_plano_deload CHECK (semanas_ate_deload IS NULL OR semanas_ate_deload BETWEEN 2 AND 16)
);

CREATE INDEX idx_plano_usuario ON plano_treino (usuario_id);
-- No máximo um plano ativo por usuário
CREATE UNIQUE INDEX uk_plano_ativo_por_usuario ON plano_treino (usuario_id) WHERE ativo;

CREATE TABLE divisao_treino (
    id            UUID PRIMARY KEY,
    plano_id      UUID        NOT NULL REFERENCES plano_treino (id) ON DELETE CASCADE,
    nome          VARCHAR(60) NOT NULL,
    ordem         INTEGER    NOT NULL,
    dias_semana   VARCHAR(13) NOT NULL DEFAULT '',
    versao        BIGINT      NOT NULL DEFAULT 0,
    criado_em     TIMESTAMPTZ NOT NULL,
    atualizado_em TIMESTAMPTZ NOT NULL,
    -- DEFERRABLE: permite reordenar (trocar A↔B) dentro de uma transação
    CONSTRAINT uk_divisao_ordem UNIQUE (plano_id, ordem) DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT ck_divisao_ordem CHECK (ordem >= 1),
    CONSTRAINT ck_divisao_dias CHECK (dias_semana ~ '^([1-7](,[1-7])*)?$')
);
COMMENT ON COLUMN divisao_treino.nome IS 'Ex.: "A - Peito e tríceps".';
COMMENT ON COLUMN divisao_treino.dias_semana IS 'Texto "1,3,5" (ISO-8601: 1 = segunda ... 7 = domingo). Vazio = sem agenda.';

CREATE TABLE exercicio_prescrito (
    id              UUID PRIMARY KEY,
    divisao_id      UUID         NOT NULL REFERENCES divisao_treino (id) ON DELETE CASCADE,
    exercicio_id    UUID         NOT NULL REFERENCES exercicio (id),
    ordem           INTEGER     NOT NULL,
    grupo_conjugado INTEGER,
    series          INTEGER     NOT NULL,
    reps_min        INTEGER     NOT NULL,
    reps_max        INTEGER     NOT NULL,
    carga_kg        NUMERIC(6, 2),
    descanso_seg    INTEGER     NOT NULL,
    rir_alvo        INTEGER,
    metodo          VARCHAR(20)  NOT NULL DEFAULT 'NORMAL',
    incremento_kg   NUMERIC(5, 2) NOT NULL DEFAULT 2.5,
    observacao      VARCHAR(500),
    versao          BIGINT      NOT NULL DEFAULT 0,
    criado_em       TIMESTAMPTZ  NOT NULL,
    atualizado_em   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_prescrito_ordem UNIQUE (divisao_id, ordem) DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT ck_prescrito_ordem CHECK (ordem >= 1),
    CONSTRAINT ck_prescrito_series CHECK (series BETWEEN 1 AND 20),
    CONSTRAINT ck_prescrito_reps CHECK (reps_min BETWEEN 1 AND 100 AND reps_max BETWEEN reps_min AND 100),
    CONSTRAINT ck_prescrito_carga CHECK (carga_kg IS NULL OR carga_kg >= 0),
    CONSTRAINT ck_prescrito_descanso CHECK (descanso_seg BETWEEN 0 AND 900),
    CONSTRAINT ck_prescrito_rir CHECK (rir_alvo IS NULL OR rir_alvo BETWEEN 0 AND 10),
    CONSTRAINT ck_prescrito_metodo CHECK (metodo IN
        ('NORMAL', 'DROP_SET', 'REST_PAUSE', 'PIRAMIDE', 'CLUSTER', 'ATE_FALHA')),
    CONSTRAINT ck_prescrito_incremento CHECK (incremento_kg > 0)
);
COMMENT ON COLUMN exercicio_prescrito.grupo_conjugado IS 'Mesmo número na divisão = feitos em sequência (bi-set / tri-set).';
COMMENT ON COLUMN exercicio_prescrito.carga_kg IS 'NULL = usar a sugestão de carga / última carga registrada.';
COMMENT ON COLUMN exercicio_prescrito.incremento_kg IS 'Quanto somar quando a progressão mandar aumentar.';

CREATE INDEX idx_prescrito_exercicio ON exercicio_prescrito (exercicio_id);


-- =====================================================================
-- EXECUÇÃO  (módulo sessao)  · o que você REALMENTE fez
-- sessao_treino 1─N serie_executada
-- =====================================================================

CREATE TABLE sessao_treino (
    id            UUID PRIMARY KEY,
    usuario_id    UUID         NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    divisao_id    UUID         REFERENCES divisao_treino (id) ON DELETE SET NULL,
    nome          VARCHAR(100) NOT NULL,
    inicio        TIMESTAMPTZ  NOT NULL,
    fim           TIMESTAMPTZ,
    rpe_sessao    INTEGER,
    deload        BOOLEAN      NOT NULL DEFAULT FALSE,
    observacao    VARCHAR(1000),
    versao        BIGINT      NOT NULL DEFAULT 0,
    criado_em     TIMESTAMPTZ  NOT NULL,
    atualizado_em TIMESTAMPTZ  NOT NULL,
    CONSTRAINT ck_sessao_periodo CHECK (fim IS NULL OR fim >= inicio),
    CONSTRAINT ck_sessao_rpe CHECK (rpe_sessao IS NULL OR rpe_sessao BETWEEN 1 AND 10)
);
COMMENT ON COLUMN sessao_treino.id IS 'Gerado pelo app: permite registrar offline e sincronizar sem duplicar.';
COMMENT ON COLUMN sessao_treino.nome IS 'Cópia do nome da divisão: o histórico continua legível se o plano for apagado.';

CREATE INDEX idx_sessao_usuario_inicio ON sessao_treino (usuario_id, inicio DESC);
CREATE INDEX idx_sessao_divisao ON sessao_treino (divisao_id);
-- No máximo um treino em andamento por usuário
CREATE UNIQUE INDEX uk_sessao_aberta_por_usuario ON sessao_treino (usuario_id) WHERE fim IS NULL;

CREATE TABLE serie_executada (
    id                     UUID PRIMARY KEY,
    sessao_id              UUID          NOT NULL REFERENCES sessao_treino (id) ON DELETE CASCADE,
    exercicio_id           UUID          NOT NULL REFERENCES exercicio (id),
    exercicio_prescrito_id UUID          REFERENCES exercicio_prescrito (id) ON DELETE SET NULL,
    numero                 INTEGER      NOT NULL,
    tipo                   VARCHAR(12)   NOT NULL DEFAULT 'TRABALHO',
    reps                   INTEGER      NOT NULL,
    carga_kg               NUMERIC(6, 2) NOT NULL DEFAULT 0,
    rir                    INTEGER,
    descanso_real_seg      INTEGER,
    concluida_em           TIMESTAMPTZ   NOT NULL,
    versao                 BIGINT      NOT NULL DEFAULT 0,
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
COMMENT ON COLUMN serie_executada.tipo IS 'AQUECIMENTO não entra em volume nem em recordes.';
COMMENT ON COLUMN serie_executada.exercicio_prescrito_id IS 'NULL = exercício extra, fora do plano.';

-- "Evolução do exercício X" e "o que fiz da última vez"
CREATE INDEX idx_serie_exercicio_data ON serie_executada (exercicio_id, concluida_em DESC);
CREATE INDEX idx_serie_prescrito ON serie_executada (exercicio_prescrito_id);


-- =====================================================================
-- SINCRONIZAÇÃO  (módulo sincronizacao)  → V6__versao_e_sincronizacao.sql
-- =====================================================================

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

-- =====================================================================
-- V7__progressao_estatistica.sql
-- =====================================================================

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

-- =====================================================================
-- V8__corpo.sql
-- =====================================================================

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

-- =====================================================================
-- V9__notificacao.sql
-- =====================================================================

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

-- =====================================================================
-- V10__redefinicao_senha.sql
-- =====================================================================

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

COMMIT;
