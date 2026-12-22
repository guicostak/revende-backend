-- Categorias de evento: lista curada, não texto livre. É ela que vira filtro na vitrine
-- e, depois, URL (`/eventos/<slug>`) — por isso o slug é identidade e tem formato fixo.
--
-- Primeira tabela com o domínio em português (ADR-0006).
--
-- `events.category` continua como está nesta versão. Ligar o evento à categoria é a
-- próxima migração, em três passos (§3.5 do CLAUDE.md): coluna nula, preenchimento,
-- obrigatoriedade.

CREATE TABLE categorias (
    id             BIGSERIAL PRIMARY KEY,
    slug           VARCHAR(40) NOT NULL,
    nome           VARCHAR(40) NOT NULL,
    -- Ordem de exibição, decidida por produto: a mais procurada primeiro. De 10 em 10
    -- para caber uma nova no meio sem renumerar as outras.
    ordem_exibicao INTEGER     NOT NULL,
    CONSTRAINT uk_categorias_slug UNIQUE (slug),
    CONSTRAINT uk_categorias_nome UNIQUE (nome),
    CONSTRAINT ck_categorias_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT ck_categorias_ordem_exibicao CHECK (ordem_exibicao > 0)
);

INSERT INTO categorias (slug, nome, ordem_exibicao) VALUES
    ('shows',     'Shows',     10),
    ('festivais', 'Festivais', 20),
    ('festas',    'Festas',    30),
    ('teatro',    'Teatro',    40),
    ('stand-up',  'Stand-up',  50),
    ('concertos', 'Concertos', 60),
    ('esportes',  'Esportes',  70),
    ('infantil',  'Infantil',  80);
