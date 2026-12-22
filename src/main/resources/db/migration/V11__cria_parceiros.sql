-- Parceiro: a plataforma que emitiu o ingresso original. Todo evento terá um, e sem ele não
-- há anúncio — é onde o ingresso troca de titular (art. 17 do Decreto). Ver
-- [[Parceiros e transferência do ingresso]] e [[ADR-0007 Eventos de parceiros como cópia sincronizada]].
--
-- Catálogo como `categorias`: entra por migração, não pela tela.
--
-- `events.parceiro_id` nasce nulo: passos 1 e 2 dos três do §3.5 do CLAUDE.md. O passo 3
-- (NOT NULL) vem quando a criação de evento passar a exigir o parceiro.

CREATE TABLE parceiros (
    id                          BIGSERIAL    PRIMARY KEY,
    slug                        VARCHAR(40)  NOT NULL,
    nome                        VARCHAR(60)  NOT NULL,
    site_url                    VARCHAR(200) NOT NULL,
    -- NA_PLATAFORMA: quem vende troca o titular no app da plataforma, e o comprador confirma.
    -- API: a Revende chama a plataforma (só depois de homologada). NAO_PERMITE: não se anuncia.
    modo_de_transferencia       VARCHAR(20)  NOT NULL,
    -- Prazo da plataforma para trocar o titular. Nulo = ainda não confirmado.
    transfere_ate_horas_antes   INTEGER,
    -- O que a plataforma exige do novo titular; é o que o checkout pede. Nulo = a confirmar.
    dados_do_novo_titular       TEXT[],
    instrucoes_de_transferencia TEXT,
    status                      VARCHAR(20)  NOT NULL DEFAULT 'ATIVO',
    created_at                  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_parceiros_slug UNIQUE (slug),
    CONSTRAINT uk_parceiros_nome UNIQUE (nome),
    CONSTRAINT ck_parceiros_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT ck_parceiros_modo CHECK (modo_de_transferencia IN ('NA_PLATAFORMA', 'API', 'NAO_PERMITE')),
    CONSTRAINT ck_parceiros_prazo CHECK (transfere_ate_horas_antes >= 0),
    CONSTRAINT ck_parceiros_dados CHECK (dados_do_novo_titular <@ ARRAY['NOME', 'EMAIL', 'CPF']),
    CONSTRAINT ck_parceiros_status CHECK (status IN ('ATIVO', 'SUSPENSO'))
);

-- Lista de esboço (decisão de 2026-12-22). Só as regras da Sympla foram conferidas na central
-- de ajuda dela: troca gratuita, até 24h antes do evento, ingresso antigo invalidado. Nas
-- outras, o modo é suposição e prazo, dados e instruções ficam nulos até alguém levantar as
-- regras de cada uma — nada disso aparece na tela antes disso.
INSERT INTO parceiros (slug, nome, site_url, modo_de_transferencia, transfere_ate_horas_antes, instrucoes_de_transferencia) VALUES
    ('sympla', 'Sympla', 'https://www.sympla.com.br', 'NA_PLATAFORMA', 24,
     'No site ou no app da Sympla, abra o ingresso, escolha "Trocar titularidade" e informe os dados de quem comprou. O ingresso antigo deixa de valer na hora.'),
    ('eventim',            'Eventim',            'https://www.eventim.com.br',      'NA_PLATAFORMA', NULL, NULL),
    ('ticketmaster',       'Ticketmaster',       'https://www.ticketmaster.com.br', 'NA_PLATAFORMA', NULL, NULL),
    ('ingresso-com',       'Ingresso.com',       'https://www.ingresso.com',        'NA_PLATAFORMA', NULL, NULL),
    ('ingresse',           'Ingresse',           'https://www.ingresse.com',        'NA_PLATAFORMA', NULL, NULL),
    ('bilheteria-digital', 'Bilheteria Digital', 'https://www.bilheteriadigital.com', 'NA_PLATAFORMA', NULL, NULL),
    ('blueticket',         'Blueticket',         'https://www.blueticket.com.br',   'NA_PLATAFORMA', NULL, NULL),
    ('uhuu',               'Uhuu',               'https://www.uhuu.com',            'NA_PLATAFORMA', NULL, NULL);

ALTER TABLE events ADD COLUMN parceiro_id BIGINT;

ALTER TABLE events
    ADD CONSTRAINT fk_events_parceiro FOREIGN KEY (parceiro_id) REFERENCES parceiros (id);

CREATE INDEX idx_events_parceiro_id ON events (parceiro_id);

-- Nulo = segue o parceiro. FALSE quando o organizador proíbe a troca de titular: na Sympla,
-- quem decide é ele, não a plataforma.
ALTER TABLE events ADD COLUMN transferencia_permitida BOOLEAN;
