-- Logo de cada plataforma, para quem anuncia reconhecer onde comprou o ingresso sem ler o nome.
--
-- Caminho relativo é servido pelo front (public/img/parceiros/): as plataformas bloqueiam a
-- própria imagem quando outro site a usa, então os arquivos são cópias dos ícones oficiais.
-- URL absoluta também vale, se um dia a logo vier de um armazenamento nosso. Sem logo (NULL),
-- a tela mostra a inicial do nome.
ALTER TABLE parceiros ADD COLUMN logo_url VARCHAR(300);

UPDATE parceiros SET logo_url = '/img/parceiros/sympla.svg'             WHERE slug = 'sympla';
UPDATE parceiros SET logo_url = '/img/parceiros/eventim.png'            WHERE slug = 'eventim';
UPDATE parceiros SET logo_url = '/img/parceiros/ticketmaster.png'       WHERE slug = 'ticketmaster';
UPDATE parceiros SET logo_url = '/img/parceiros/ingresso-com.png'       WHERE slug = 'ingresso-com';
UPDATE parceiros SET logo_url = '/img/parceiros/ingresse.svg'           WHERE slug = 'ingresse';
UPDATE parceiros SET logo_url = '/img/parceiros/bilheteria-digital.png' WHERE slug = 'bilheteria-digital';
UPDATE parceiros SET logo_url = '/img/parceiros/uhuu.svg'               WHERE slug = 'uhuu';
-- Blueticket: o site não publica um ícone que dê para copiar. Fica com a inicial.
