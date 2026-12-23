-- A Ingresse vinha em SVG que pintava o ícone de preto e não aparecia; passa ao ícone do app.
-- A Blueticket, que estava sem logo, ganha o ícone do app. Os arquivos ficam no front, em
-- public/img/parceiros/ (a Ticketmaster mudou só o arquivo, o caminho é o mesmo).
UPDATE parceiros SET logo_url = '/img/parceiros/ingresse.png'   WHERE slug = 'ingresse';
UPDATE parceiros SET logo_url = '/img/parceiros/blueticket.png' WHERE slug = 'blueticket';
