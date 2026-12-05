-- =====================================================================
-- Catálogo global de exercícios (usuario_id = NULL)
-- Rodar depois de schema.sql. Pode rodar de novo: nomes já existentes são ignorados.
--
-- Grupos: "GRUPO:P" = músculo principal, "GRUPO:S" = secundário.
-- =====================================================================

BEGIN;

WITH dados (nome, equipamento, tipo, grupos) AS (
    VALUES
    -- Peito
    ('Supino reto com barra',        'BARRA',         'COMPOSTO', ARRAY ['PEITO:P', 'TRICEPS:S', 'OMBRO:S']),
    ('Supino inclinado com halteres','HALTER',        'COMPOSTO', ARRAY ['PEITO:P', 'OMBRO:S', 'TRICEPS:S']),
    ('Crucifixo na máquina',         'MAQUINA',       'ISOLADO',  ARRAY ['PEITO:P']),
    ('Crossover no cabo',            'CABO',          'ISOLADO',  ARRAY ['PEITO:P']),
    ('Flexão de braço',              'PESO_CORPORAL', 'COMPOSTO', ARRAY ['PEITO:P', 'TRICEPS:S', 'OMBRO:S']),
    -- Costas
    ('Puxada frontal',               'CABO',          'COMPOSTO', ARRAY ['COSTAS:P', 'BICEPS:S']),
    ('Barra fixa',                   'PESO_CORPORAL', 'COMPOSTO', ARRAY ['COSTAS:P', 'BICEPS:S']),
    ('Remada curvada com barra',     'BARRA',         'COMPOSTO', ARRAY ['COSTAS:P', 'BICEPS:S', 'LOMBAR:S']),
    ('Remada baixa no cabo',         'CABO',          'COMPOSTO', ARRAY ['COSTAS:P', 'BICEPS:S']),
    ('Remada unilateral com halter', 'HALTER',        'COMPOSTO', ARRAY ['COSTAS:P', 'BICEPS:S']),
    ('Levantamento terra',           'BARRA',         'COMPOSTO', ARRAY ['POSTERIOR_COXA:P', 'GLUTEO:P', 'LOMBAR:P', 'COSTAS:S', 'TRAPEZIO:S']),
    -- Ombro
    ('Desenvolvimento com halteres', 'HALTER',        'COMPOSTO', ARRAY ['OMBRO:P', 'TRICEPS:S']),
    ('Elevação lateral',             'HALTER',        'ISOLADO',  ARRAY ['OMBRO:P']),
    ('Crucifixo inverso',            'MAQUINA',       'ISOLADO',  ARRAY ['OMBRO:P', 'COSTAS:S']),
    ('Encolhimento com halteres',    'HALTER',        'ISOLADO',  ARRAY ['TRAPEZIO:P']),
    -- Braços
    ('Rosca direta com barra',       'BARRA',         'ISOLADO',  ARRAY ['BICEPS:P', 'ANTEBRACO:S']),
    ('Rosca martelo',                'HALTER',        'ISOLADO',  ARRAY ['BICEPS:P', 'ANTEBRACO:P']),
    ('Tríceps na polia',             'CABO',          'ISOLADO',  ARRAY ['TRICEPS:P']),
    ('Tríceps francês',              'HALTER',        'ISOLADO',  ARRAY ['TRICEPS:P']),
    ('Mergulho nas paralelas',       'PESO_CORPORAL', 'COMPOSTO', ARRAY ['TRICEPS:P', 'PEITO:S', 'OMBRO:S']),
    -- Pernas
    ('Agachamento livre',            'BARRA',         'COMPOSTO', ARRAY ['QUADRICEPS:P', 'GLUTEO:P', 'ADUTOR:S', 'LOMBAR:S']),
    ('Leg press 45°',                'MAQUINA',       'COMPOSTO', ARRAY ['QUADRICEPS:P', 'GLUTEO:S']),
    ('Cadeira extensora',            'MAQUINA',       'ISOLADO',  ARRAY ['QUADRICEPS:P']),
    ('Mesa flexora',                 'MAQUINA',       'ISOLADO',  ARRAY ['POSTERIOR_COXA:P']),
    ('Stiff com barra',              'BARRA',         'COMPOSTO', ARRAY ['POSTERIOR_COXA:P', 'GLUTEO:S', 'LOMBAR:S']),
    ('Afundo com halteres',          'HALTER',        'COMPOSTO', ARRAY ['QUADRICEPS:P', 'GLUTEO:P']),
    ('Elevação pélvica',             'BARRA',         'COMPOSTO', ARRAY ['GLUTEO:P', 'POSTERIOR_COXA:S']),
    ('Cadeira adutora',              'MAQUINA',       'ISOLADO',  ARRAY ['ADUTOR:P']),
    ('Panturrilha em pé',            'MAQUINA',       'ISOLADO',  ARRAY ['PANTURRILHA:P']),
    -- Core
    ('Prancha',                      'PESO_CORPORAL', 'ISOLADO',  ARRAY ['ABDOMEN:P']),
    ('Abdominal na polia',           'CABO',          'ISOLADO',  ARRAY ['ABDOMEN:P'])
),
novos AS (
    INSERT INTO exercicio (id, usuario_id, nome, equipamento, tipo, ativo, criado_em, atualizado_em)
    SELECT gen_random_uuid(), NULL, d.nome, d.equipamento, d.tipo, TRUE, now(), now()
    FROM dados d
    WHERE NOT EXISTS (
        SELECT 1 FROM exercicio e WHERE e.usuario_id IS NULL AND LOWER(e.nome) = LOWER(d.nome)
    )
    RETURNING id, nome
)
INSERT INTO exercicio_grupo_muscular (exercicio_id, grupo_muscular, principal)
SELECT n.id, split_part(g, ':', 1), split_part(g, ':', 2) = 'P'
FROM novos n
JOIN dados d ON d.nome = n.nome
CROSS JOIN LATERAL unnest(d.grupos) AS g;

COMMIT;
