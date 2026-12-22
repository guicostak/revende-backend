-- Revisão da lista de categorias (2026-12-22), comparada com os sites de ingresso que o
-- comprador brasileiro já usa:
--
--   Sympla       Festas e shows · Teatros e espetáculos · Esportes · Stand Up Comedy · ...
--   Eventim      Shows & Música · Festivais & Rodeios · Espetáculos · Infantil & Família · Esportes
--   Ingresso.com Shows · Teatros · Esportes · Eventos · Exposições · Stand Up
--
-- Ficam as que aparecem em quase todos e que têm revenda: ingresso com data, lugar
-- limitado e que esgota. "Concertos" não é categoria em nenhum deles (a Eventim põe em
-- Shows & Música) e sai. Ficam de fora, de propósito, as que existem lá mas não têm
-- revenda entre pessoas: grátis, cursos, congressos, passeios, exposições.
--
-- Os slugs não mudam: são identidade e já estão em links (`/?categoria=teatro`).

-- Evento de concerto passa para Shows antes de a categoria sair (a FK não deixaria).
UPDATE events
SET categoria_id = (SELECT id FROM categorias WHERE slug = 'shows')
WHERE categoria_id = (SELECT id FROM categorias WHERE slug = 'concertos');

DELETE FROM categorias WHERE slug = 'concertos';

UPDATE categorias SET nome = 'Teatro e espetáculos' WHERE slug = 'teatro';
UPDATE categorias SET nome = 'Infantil e família'   WHERE slug = 'infantil';

-- Ordem pela frequência nos sites acima e pelo peso na revenda: shows e festivais
-- esgotam primeiro; esporte (futebol, sobretudo) é a outra metade do cambismo no Brasil.
UPDATE categorias SET ordem_exibicao = CASE slug
    WHEN 'shows'     THEN 10
    WHEN 'festivais' THEN 20
    WHEN 'esportes'  THEN 30
    WHEN 'festas'    THEN 40
    WHEN 'teatro'    THEN 50
    WHEN 'stand-up'  THEN 60
    WHEN 'infantil'  THEN 70
END;

-- `events.category` (legado, ainda exibido) recebe o nome oficial, como já acontece com
-- todo evento criado depois da V7.
UPDATE events e
SET category = c.nome
FROM categorias c
WHERE e.categoria_id = c.id;
