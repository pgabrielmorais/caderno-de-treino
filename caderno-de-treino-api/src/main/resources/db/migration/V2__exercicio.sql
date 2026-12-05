-- Módulo exercicio: catálogo global (usuario_id NULL) + exercícios personalizados de cada usuário.

CREATE TABLE exercicio (
    id            UUID PRIMARY KEY,
    usuario_id    UUID          REFERENCES usuario (id) ON DELETE CASCADE,
    nome          VARCHAR(120)  NOT NULL,
    equipamento   VARCHAR(20)   NOT NULL,
    tipo          VARCHAR(10)   NOT NULL,
    instrucoes    VARCHAR(2000),
    ativo         BOOLEAN       NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMPTZ   NOT NULL,
    atualizado_em TIMESTAMPTZ   NOT NULL,
    CONSTRAINT ck_exercicio_equipamento CHECK (equipamento IN
        ('BARRA', 'HALTER', 'MAQUINA', 'CABO', 'SMITH', 'PESO_CORPORAL', 'KETTLEBELL', 'ELASTICO', 'OUTRO')),
    CONSTRAINT ck_exercicio_tipo CHECK (tipo IN ('COMPOSTO', 'ISOLADO'))
);

-- Nome único (sem diferenciar maiúsculas) dentro do catálogo global e dentro de cada usuário.
-- Parcial (WHERE ativo): um exercício desativado libera o nome para ser criado de novo.
CREATE UNIQUE INDEX uk_exercicio_nome
    ON exercicio (COALESCE(usuario_id, '00000000-0000-0000-0000-000000000000'::UUID), LOWER(nome))
    WHERE ativo;
CREATE INDEX idx_exercicio_usuario ON exercicio (usuario_id) WHERE usuario_id IS NOT NULL;

CREATE TABLE exercicio_grupo_muscular (
    exercicio_id   UUID        NOT NULL REFERENCES exercicio (id) ON DELETE CASCADE,
    grupo_muscular VARCHAR(20) NOT NULL,
    principal      BOOLEAN     NOT NULL,
    PRIMARY KEY (exercicio_id, grupo_muscular),
    CONSTRAINT ck_egm_grupo CHECK (grupo_muscular IN
        ('PEITO', 'COSTAS', 'OMBRO', 'TRAPEZIO', 'BICEPS', 'TRICEPS', 'ANTEBRACO', 'ABDOMEN',
         'LOMBAR', 'QUADRICEPS', 'POSTERIOR_COXA', 'GLUTEO', 'ADUTOR', 'PANTURRILHA'))
);

CREATE INDEX idx_egm_grupo ON exercicio_grupo_muscular (grupo_muscular);
