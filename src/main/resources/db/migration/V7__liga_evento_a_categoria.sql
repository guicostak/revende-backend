-- Uma categoria por evento (decisão de modelagem de 2026-12-22, ver [[Categoria]]).
--
-- Passos 1 e 2 dos três do §3.5 do CLAUDE.md: a coluna nasce nula e é preenchida a partir
-- do texto livre que já existe. O passo 3 (NOT NULL) é outra migração, depois que nenhum
-- evento ficar sem categoria e a coluna `category` deixar de ser lida.
--
-- `events.category` continua sendo gravada (com o nome da categoria) enquanto a vitrine e
-- a resposta da API leem dela.

ALTER TABLE events ADD COLUMN categoria_id BIGINT;

ALTER TABLE events
    ADD CONSTRAINT fk_events_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id);

-- Filtro por categoria na vitrine e, depois, `/eventos/<slug>`.
CREATE INDEX idx_events_categoria_id ON events (categoria_id);

-- O texto livre vira a categoria equivalente. O que não casar fica nulo e aparece na
-- verificação do passo 3 — melhor que adivinhar.
UPDATE events e
SET categoria_id = c.id
FROM categorias c
WHERE c.slug = CASE lower(trim(e.category))
        WHEN 'show'      THEN 'shows'
        WHEN 'shows'     THEN 'shows'
        WHEN 'festival'  THEN 'festivais'
        WHEN 'festivais' THEN 'festivais'
        WHEN 'festa'     THEN 'festas'
        WHEN 'festas'    THEN 'festas'
        WHEN 'teatro'    THEN 'teatro'
        WHEN 'stand-up'  THEN 'stand-up'
        WHEN 'stand up'  THEN 'stand-up'
        WHEN 'comédia'   THEN 'stand-up'
        WHEN 'comedia'   THEN 'stand-up'
        WHEN 'concerto'  THEN 'concertos'
        WHEN 'concertos' THEN 'concertos'
        WHEN 'esporte'   THEN 'esportes'
        WHEN 'esportes'  THEN 'esportes'
        WHEN 'infantil'  THEN 'infantil'
    END;
