-- O tipo de ingresso deixa de ser uma lista fixa (inteira, meia, VIP, backstage) e passa a ser
-- do evento: cada um vende os seus — Pista, Pista Premium, Camarote, Cadeira Superior. Quem
-- anuncia escolhe da lista do evento. Ver [[Tipo de Ingresso]].
CREATE TABLE tipos_de_ingresso (
    id           BIGSERIAL    PRIMARY KEY,
    event_id     BIGINT       NOT NULL,
    nome         VARCHAR(80)  NOT NULL,
    -- Meia-entrada (Lei 12.933/2013): quem usa o ingresso precisa comprovar o direito na
    -- entrada. O anúncio avisa quem compra.
    meia_entrada BOOLEAN      NOT NULL DEFAULT FALSE,
    -- Ordem em que o evento apresenta os tipos; empate, pelo nome.
    ordem        INTEGER      NOT NULL DEFAULT 0,
    CONSTRAINT fk_tipos_de_ingresso_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT uk_tipos_de_ingresso_event_nome UNIQUE (event_id, nome),
    -- Alvo da chave composta do anúncio: o tipo tem que ser do mesmo evento do anúncio.
    CONSTRAINT uk_tipos_de_ingresso_id_event UNIQUE (id, event_id)
);

-- Todo evento que já existe ganha os dois tipos que a lei garante em evento cultural e
-- esportivo; VIP e Backstage, só onde algum anúncio já os usava.
INSERT INTO tipos_de_ingresso (event_id, nome, meia_entrada, ordem)
SELECT e.id, t.nome, t.meia_entrada, t.ordem
FROM events e
CROSS JOIN (VALUES ('Inteira', FALSE, 1), ('Meia-entrada', TRUE, 2)) AS t(nome, meia_entrada, ordem);

INSERT INTO tipos_de_ingresso (event_id, nome, ordem)
SELECT DISTINCT l.event_id,
       CASE l.ticket_type WHEN 'VIP' THEN 'VIP' ELSE 'Backstage' END,
       CASE l.ticket_type WHEN 'VIP' THEN 3 ELSE 4 END
FROM ticket_listings l
WHERE l.ticket_type IN ('VIP', 'BACKSTAGE');

ALTER TABLE ticket_listings ADD COLUMN tipo_de_ingresso_id BIGINT;

UPDATE ticket_listings l
SET tipo_de_ingresso_id = t.id
FROM tipos_de_ingresso t
WHERE t.event_id = l.event_id
  AND t.nome = CASE l.ticket_type
                   WHEN 'INTEIRA' THEN 'Inteira'
                   WHEN 'MEIA' THEN 'Meia-entrada'
                   WHEN 'VIP' THEN 'VIP'
                   ELSE 'Backstage'
               END;

-- A chave inclui o evento: um anúncio não consegue apontar para o tipo de outro evento,
-- nem por erro no código.
ALTER TABLE ticket_listings
    ALTER COLUMN tipo_de_ingresso_id SET NOT NULL,
    ADD CONSTRAINT fk_listings_tipo_de_ingresso
        FOREIGN KEY (tipo_de_ingresso_id, event_id) REFERENCES tipos_de_ingresso (id, event_id) ON DELETE RESTRICT,
    DROP COLUMN ticket_type;

CREATE INDEX idx_listings_tipo_de_ingresso ON ticket_listings (tipo_de_ingresso_id);
