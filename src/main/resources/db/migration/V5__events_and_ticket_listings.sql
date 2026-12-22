-- Catálogo e marketplace voltam no modelo novo: cada tabela é um agregado, e um anúncio
-- referencia evento e vendedor só por id.

CREATE TABLE events (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(160)  NOT NULL,
    description VARCHAR(2000),
    -- Instante, não data local: o servidor do front roda em UTC e precisa saber a hora
    -- certa para mostrar "Hoje" e "Amanhã".
    starts_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    venue       VARCHAR(160)  NOT NULL,
    city        VARCHAR(100)  NOT NULL,
    category    VARCHAR(60),
    image_url   VARCHAR(500),
    -- Quem cadastrou. Sem papel de curador ainda (RN-010), a autoria é o mínimo para
    -- conseguir limpar o catálogo depois.
    created_by  BIGINT        NOT NULL,
    created_at  TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_events_created_by FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE RESTRICT
);

CREATE TABLE ticket_listings (
    id             BIGSERIAL PRIMARY KEY,
    event_id       BIGINT        NOT NULL,
    seller_id      BIGINT        NOT NULL,
    ticket_type    VARCHAR(20)   NOT NULL,
    original_price NUMERIC(10, 2) NOT NULL,
    price          NUMERIC(10, 2) NOT NULL,
    quantity       INTEGER       NOT NULL,
    description    VARCHAR(1000),
    status         VARCHAR(20)   NOT NULL,
    created_at     TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    -- RESTRICT nos dois: anúncio é histórico (RN-012), e apagar evento ou conta não pode
    -- levar a venda junto.
    CONSTRAINT fk_listings_event  FOREIGN KEY (event_id)  REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT fk_listings_seller FOREIGN KEY (seller_id) REFERENCES users (id)  ON DELETE RESTRICT,
    CONSTRAINT ck_listings_ticket_type CHECK (ticket_type IN ('INTEIRA', 'MEIA', 'VIP', 'BACKSTAGE')),
    CONSTRAINT ck_listings_status      CHECK (status IN ('ATIVO', 'VENDIDO', 'CANCELADO')),
    CONSTRAINT ck_listings_prices      CHECK (original_price > 0 AND price > 0),
    CONSTRAINT ck_listings_quantity    CHECK (quantity >= 1)
);

-- Vitrine: anúncios ativos de eventos futuros, filtrados por evento ou cidade.
CREATE INDEX idx_events_starts_at          ON events (starts_at);
CREATE INDEX idx_events_city               ON events (lower(city));
CREATE INDEX idx_listings_status_event     ON ticket_listings (status, event_id);
CREATE INDEX idx_listings_seller_created   ON ticket_listings (seller_id, created_at DESC);
CREATE INDEX idx_events_created_by         ON events (created_by);
