-- Busca de eventos por trecho do nome, do local ou da cidade, sem diferença de acento nem de
-- caixa: "mare alta" acha "Festival Maré Alta", "allianz" acha o evento pelo local. É a
-- busca do campo de evento no /anunciar, que consulta a cada pausa na digitação.
CREATE EXTENSION IF NOT EXISTS unaccent;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- `unaccent()` não pode entrar em índice nem em coluna gerada: é STABLE, porque o dicionário
-- poderia mudar. Com o dicionário fixado, o resultado só depende do texto.
CREATE FUNCTION sem_acento(texto TEXT) RETURNS TEXT
    LANGUAGE sql IMMUTABLE PARALLEL SAFE STRICT
AS $$ SELECT public.unaccent('public.unaccent'::regdictionary, texto) $$;

-- O texto em que se procura, já sem acento e em minúsculas, mantido pelo próprio banco.
ALTER TABLE events
    ADD COLUMN busca TEXT GENERATED ALWAYS AS (lower(sem_acento(name || ' ' || venue || ' ' || city))) STORED;

-- Trigramas: `LIKE '%trecho%'` usa o índice, o que uma árvore B comum não faz com o curinga
-- no começo.
CREATE INDEX idx_events_busca ON events USING gin (busca gin_trgm_ops);
