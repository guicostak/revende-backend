-- Vitrine de demonstração. Só roda onde `SPRING_FLYWAY_LOCATIONS` inclui `classpath:db/demo`:
-- o ambiente de testes no Render usa para o site ter o que mostrar. Eventos, vendedores e
-- anúncios são fictícios; os locais existem.
--
-- Roda de novo a cada vez que a aplicação sobe — ${flyway:timestamp} muda o checksum — e
-- reescreve datas e anúncios. Assim a vitrine nunca envelhece, e qualquer teste feito com
-- estes anúncios (marcar como vendido, cancelar) volta ao estado inicial.
--
-- Ninguém entra como estes vendedores: a senha é o hash de um valor aleatório descartado,
-- e o domínio `.invalid` não recebe e-mail. Ids a partir de 100001 para não cruzar com
-- contas e eventos criados de verdade.
--
-- Fotos de rosto do Unsplash (licença livre). Cinco vendedores ficam sem foto de propósito:
-- é o caso da maioria das contas novas, e a vitrine precisa mostrar a inicial no lugar.
--
-- Para retirar tudo: tire a pasta de SPRING_FLYWAY_LOCATIONS e apague os ids >= 100001 em ticket_listings,
-- events e users, nesta ordem.

INSERT INTO users (id, name, email, password_hash, status, email_verified, profile_picture_url, created_at, updated_at) VALUES
    (100001, 'Ana Paula Ribeiro',       'ana.ribeiro@demonstracao.invalid',    '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '730 days', now()),
    (100002, 'Thiago Almeida',          'thiago.almeida@demonstracao.invalid', '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1564564244660-5d73c057f2d2?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '420 days', now()),
    (100003, 'Camila Nogueira',         'camila.nogueira@demonstracao.invalid','{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1662850886700-4ec19bd30d11?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '260 days', now()),
    (100004, 'Gabriel Ferreira',        'gabriel.ferreira@demonstracao.invalid','{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '180 days', now()),
    (100005, 'Juliana Santos',          'juliana.santos@demonstracao.invalid', '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1548382131-e0ebb1f0cdea?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '95 days',  now()),
    (100006, 'Pedro Henrique Oliveira', 'pedro.oliveira@demonstracao.invalid', '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1522529599102-193c0d76b5b6?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '40 days',  now()),
    (100007, 'Larissa Mendes',          'larissa.mendes@demonstracao.invalid', '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, NULL, now() - interval '15 days',  now()),
    (100008, 'Felipe Carvalho',         'felipe.carvalho@demonstracao.invalid','{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1568602471122-7832951cc4c5?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '600 days', now()),
    (100009, 'Renata Azevedo',          'renata.azevedo@demonstracao.invalid', '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, NULL, now() - interval '300 days', now()),
    (100010, 'Bruno Teixeira',          'bruno.teixeira@demonstracao.invalid', '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, NULL, now() - interval '8 days',   now())
ON CONFLICT (id) DO UPDATE SET profile_picture_url = EXCLUDED.profile_picture_url;

-- Dia de hoje em São Paulo, à meia-noite: a base para "daqui a N dias, às HH:MM".
WITH base AS (SELECT date_trunc('day', now() AT TIME ZONE 'America/Sao_Paulo') AS dia)
INSERT INTO events (id, name, description, starts_at, venue, city, category, categoria_id, image_url, created_by, created_at)
SELECT v.id, v.name, v.description,
       (base.dia + v.quando) AT TIME ZONE 'America/Sao_Paulo',
       v.venue, v.city, c.nome, c.id,
       CASE WHEN v.foto IS NULL THEN NULL
            ELSE 'https://images.unsplash.com/photo-' || v.foto || '?w=1600&q=80&auto=format&fit=crop' END,
       100001, now() - interval '20 days'
FROM base, (VALUES
    -- Festivais
    (100001, 'Festival Maré Alta', 'Três palcos, vinte atrações e área gastronômica. Portões abertos a partir das 13h.',
             interval '9 days 14 hours', 'Parque Ibirapuera', 'São Paulo', 'festivais', '1468359601543-843bfaef291a'),
    (100002, 'Rota Sertaneja Festival', 'Os maiores nomes do sertanejo universitário numa noite só, com palco 360°.',
             interval '16 days 16 hours', 'Estádio Serra Dourada', 'Goiânia', 'festivais', '1501386761578-eac5c94b800a'),
    (100003, 'Festival Pôr do Sol', 'Música brasileira à beira-mar, do fim da tarde até a meia-noite.',
             interval '30 days 15 hours', 'Parque de Coqueiros', 'Florianópolis', 'festivais', '1492684223066-81342ee5ff30'),
    -- Shows
    (100004, 'Vento Norte — Turnê 20 Anos', 'A banda revisita os discos que marcaram duas décadas, com convidados especiais.',
             interval '4 days 20 hours', 'Allianz Parque', 'São Paulo', 'shows', '1501281668745-f7f57925c3b4'),
    (100005, 'Marina Sol — Turnê Mar Aberto', 'Show de lançamento do quarto álbum, com banda completa e orquestra de cordas.',
             interval '11 days 21 hours', 'Jeunesse Arena', 'Rio de Janeiro', 'shows', '1516450360452-9312f5e86fc7'),
    (100006, 'Os Paralelos — Acústico', 'Voz, violão e piano num formato intimista. Classificação 14 anos.',
             interval '19 days 21 hours', 'Teatro Bradesco', 'São Paulo', 'shows', '1507676184212-d03ab07a01bf'),
    (100007, 'Noite de Jazz no Parque', 'Quarteto instrumental com repertório de standards e bossa nova.',
             interval '6 days 20 hours 30 minutes', 'Auditório Ibirapuera', 'São Paulo', 'shows', '1415201364774-f6f0bb35f28f'),
    (100008, 'Forró de Pé de Serra', 'Trio de sanfona, zabumba e triângulo até o dia clarear.',
             interval '13 days 22 hours', 'Classic Hall', 'Recife', 'shows', '1524368535928-5b5e00ddc76b'),
    (100009, 'Axé na Arena', 'Bloco de verão em versão estádio, com trio elétrico no gramado.',
             interval '23 days 19 hours', 'Arena Fonte Nova', 'Salvador', 'shows', '1549451371-64aa98a6f660'),
    (100010, 'Tributo aos Anos 90', 'Banda tributo toca os hinos do rock alternativo dos anos 90.',
             interval '8 days 21 hours', 'Pepsi on Stage', 'Porto Alegre', 'shows', '1499364615650-ec38552f4f34'),
    (100011, 'Roda de Samba da Lapa', NULL,
             interval '22 hours', 'Vivo Rio', 'Rio de Janeiro', 'shows', NULL),
    (100027, 'Orquestra no Lago', 'Concerto ao ar livre com clássicos da música popular brasileira.',
             interval '21 days 19 hours 30 minutes', 'Concha Acústica', 'Brasília', 'shows', '1478147427282-58a87a120781'),
    -- Esportes
    (100012, 'Clássico Estadual: Tubarões x Falcões', 'Rodada decisiva do campeonato estadual. Abertura dos portões às 14h.',
             interval '5 days 16 hours', 'Maracanã', 'Rio de Janeiro', 'esportes', '1431324155629-1a6deb1dec8d'),
    (100013, 'Final da Liga de Basquete', 'Jogo 3 da série final. Quem vencer leva o título.',
             interval '14 days 19 hours', 'Ginásio do Ibirapuera', 'São Paulo', 'esportes', '1546519638-68e109498ffc'),
    (100014, 'Meia Maratona Noturna', 'Percurso de 21 km pela região central, com largada às 19h.',
             interval '20 days 19 hours', 'Praça da Liberdade', 'Belo Horizonte', 'esportes', '1461896836934-ffe607ba8211'),
    (100015, 'Semifinal da Copa Regional: Leões x Guerreiros', 'Jogo de volta. O vencedor vai à final.',
             interval '2 days 21 hours 30 minutes', 'Mineirão', 'Belo Horizonte', 'esportes', '1574629810360-7efbbe195018'),
    -- Festas
    (100016, 'Festa Neon', 'Pista com projeções e DJs de house e funk. Proibida a entrada de menores de 18 anos.',
             interval '3 days 23 hours 30 minutes', 'Audio', 'São Paulo', 'festas', '1566737236500-c8ac43014a67'),
    (100017, 'Sunset Session', 'Música eletrônica do pôr do sol à noite, com vista para o mar.',
             interval '12 days 17 hours', 'Praia Brava', 'Itajaí', 'festas', '1470229722913-7c0e2dbbafd3'),
    (100018, 'Baile Universitário', 'A maior festa de formandos do ano, com quatro ambientes.',
             interval '7 days 23 hours', 'Espaço das Américas', 'São Paulo', 'festas', '1574391884720-bbc3740c59d1'),
    (100019, 'Open Bar Anos 2000', 'Só hits dos anos 2000, open bar de cerveja e drinks até as 3h.',
             interval '10 days 23 hours', 'Opinião', 'Porto Alegre', 'festas', '1429514513361-8fa32282fd5f'),
    -- Teatro e espetáculos
    (100020, 'Cidade das Luzes — O Musical', 'Musical original com 30 artistas em cena e orquestra ao vivo.',
             interval '15 days 20 hours', 'Teatro Renault', 'São Paulo', 'teatro', '1503095396549-807759245b35'),
    (100021, 'O Quebra-Nozes', 'Balé clássico em dois atos, com a orquestra sinfônica da casa.',
             interval '6 days 19 hours', 'Theatro Municipal', 'Rio de Janeiro', 'teatro', '1585699324551-f6c309eedeca'),
    (100022, 'A Última Sessão', 'Comédia dramática sobre o último dia de um cinema de rua. Classificação 12 anos.',
             interval '25 days 20 hours', 'Teatro Guaíra', 'Curitiba', 'teatro', NULL),
    -- Stand-up
    (100023, 'Noite do Riso', 'Quatro comediantes, uma noite. Contém palavrões.',
             interval '2 days 21 hours', 'Teatro Gazeta', 'São Paulo', 'stand-up', '1527224857830-43a7acc85260'),
    (100024, 'Sem Filtro — Stand-up', 'Show solo com material novo, gravado para especial de streaming.',
             interval '17 days 20 hours', 'Cineteatro São Luiz', 'Fortaleza', 'stand-up', '1516280440614-37939bbacd81'),
    -- Infantil e família
    (100025, 'Circo Encantado', 'Acrobatas, palhaços e mágica para toda a família. Duração de 90 minutos.',
             interval '5 days 16 hours', 'Parque Villa-Lobos', 'São Paulo', 'infantil', '1503454537195-1dcabb73ffb9'),
    (100026, 'A Floresta Mágica', 'Musical infantil com bonecos gigantes. Recomendado a partir de 3 anos.',
             interval '9 days 15 hours', 'Teatro Positivo', 'Curitiba', 'infantil', '1513151233558-d860c5398176')
) AS v(id, name, description, quando, venue, city, categoria, foto)
JOIN categorias c ON c.slug = v.categoria
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name, description = EXCLUDED.description, starts_at = EXCLUDED.starts_at,
    venue = EXCLUDED.venue, city = EXCLUDED.city, category = EXCLUDED.category,
    categoria_id = EXCLUDED.categoria_id, image_url = EXCLUDED.image_url;

-- Cada evento fictício sai por uma das plataformas da lista de esboço (V11), em rodízio pelo id.
UPDATE events e
SET parceiro_id = p.id
FROM parceiros p
WHERE e.id >= 100001
  AND p.slug = (ARRAY['sympla', 'eventim', 'ticketmaster', 'ingresso-com', 'ingresse',
                      'bilheteria-digital', 'blueticket', 'uhuu'])[1 + e.id % 8];

INSERT INTO ticket_listings
    (id, event_id, seller_id, ticket_type, original_price, price, quantity, description, status, created_at, updated_at)
SELECT v.id, v.evento, v.vendedor, v.tipo, v.original, v.preco, v.quantidade, v.descricao, v.status,
       now() - v.ha, now() - v.ha
FROM (VALUES
    -- Festival Maré Alta: seis ofertas, o carro-chefe do carrossel
    (100001, 100001, 100002, 'INTEIRA',    690.00,  590.00, 2, 'Pista. Viagem de trabalho caiu bem na data do festival.', 'ATIVO', interval '2 days'),
    (100002, 100001, 100005, 'MEIA',       345.00,  345.00, 1, 'Meia-entrada estudante: quem usar precisa apresentar a carteirinha na entrada.', 'ATIVO', interval '6 hours'),
    (100003, 100001, 100008, 'VIP',       1490.00, 1290.00, 2, 'Área VIP com open bar e banheiro exclusivo. Transfiro pelo app oficial.', 'ATIVO', interval '1 day'),
    (100004, 100001, 100003, 'INTEIRA',    690.00,  640.00, 1, 'Pista, comprei no primeiro lote.', 'ATIVO', interval '3 days'),
    (100005, 100001, 100010, 'INTEIRA',    690.00,  520.00, 4, 'O grupo desistiu. Vendo os quatro juntos ou separados.', 'ATIVO', interval '40 minutes'),
    (100006, 100001, 100006, 'BACKSTAGE', 2200.00, 1900.00, 1, 'Credencial backstage com acesso à área de convidados.', 'ATIVO', interval '5 days'),
    (100007, 100001, 100001, 'INTEIRA',    690.00,  600.00, 1, NULL, 'VENDIDO', interval '9 days'),
    -- Vento Norte
    (100008, 100004, 100001, 'INTEIRA',    380.00,  350.00, 2, 'Pista comum. Faço a troca de titularidade pelo site da bilheteria.', 'ATIVO', interval '4 days'),
    (100009, 100004, 100004, 'VIP',        780.00,  700.00, 2, 'Pista premium, pertinho do palco.', 'ATIVO', interval '20 hours'),
    (100010, 100004, 100007, 'MEIA',       190.00,  190.00, 1, 'Meia-entrada de professor.', 'ATIVO', interval '2 hours'),
    (100011, 100004, 100009, 'INTEIRA',    290.00,  250.00, 3, 'Cadeira superior, setor Oeste. Três lugares lado a lado.', 'ATIVO', interval '2 days'),
    (100012, 100004, 100002, 'INTEIRA',    380.00,  330.00, 1, 'Fiquei sem companhia para o show.', 'ATIVO', interval '7 days'),
    (100013, 100004, 100006, 'INTEIRA',    380.00,  340.00, 1, NULL, 'CANCELADO', interval '10 days'),
    -- Marina Sol
    (100014, 100005, 100003, 'INTEIRA',    260.00,  220.00, 2, 'Pista. Mudei de cidade e não consigo mais ir.', 'ATIVO', interval '3 days'),
    (100015, 100005, 100008, 'VIP',        520.00,  480.00, 2, 'Camarote com vista lateral do palco.', 'ATIVO', interval '1 day'),
    (100016, 100005, 100005, 'INTEIRA',    260.00,  260.00, 1, NULL, 'ATIVO', interval '11 hours'),
    (100017, 100005, 100009, 'MEIA',       130.00,  110.00, 2, 'Meia-entrada: precisa levar o comprovante do benefício.', 'ATIVO', interval '6 days'),
    -- Rota Sertaneja
    (100018, 100002, 100004, 'INTEIRA',    220.00,  180.00, 3, 'Pista. Os três vieram num combo.', 'ATIVO', interval '5 days'),
    (100019, 100002, 100001, 'VIP',        450.00,  400.00, 2, 'Área VIP com open bar.', 'ATIVO', interval '2 days'),
    (100020, 100002, 100007, 'INTEIRA',    220.00,  200.00, 1, NULL, 'ATIVO', interval '9 hours'),
    (100021, 100002, 100010, 'MEIA',       110.00,   95.00, 2, 'Meia-entrada estudante.', 'ATIVO', interval '1 day'),
    -- Clássico no Maracanã
    (100022, 100012, 100006, 'INTEIRA',    120.00,  100.00, 2, 'Setor Norte, arquibancada.', 'ATIVO', interval '1 day'),
    (100023, 100012, 100002, 'INTEIRA',    220.00,  200.00, 1, 'Leste inferior, cadeira numerada.', 'ATIVO', interval '3 hours'),
    (100024, 100012, 100009, 'VIP',        480.00,  420.00, 2, 'Camarote com buffet e estacionamento.', 'ATIVO', interval '2 days'),
    (100025, 100012, 100003, 'MEIA',        60.00,   60.00, 4, 'Meia-entrada. Vendo os quatro juntos.', 'ATIVO', interval '4 days'),
    -- Axé na Arena
    (100026, 100009, 100005, 'INTEIRA',    180.00,  150.00, 2, 'Pista, lote promocional.', 'ATIVO', interval '6 days'),
    (100027, 100009, 100008, 'VIP',        360.00,  320.00, 1, 'Camarote com open bar.', 'ATIVO', interval '2 days'),
    (100028, 100009, 100010, 'INTEIRA',    180.00,  170.00, 2, NULL, 'ATIVO', interval '15 hours'),
    -- Festa Neon
    (100029, 100016, 100007, 'INTEIRA',    120.00,   90.00, 2, 'Segundo lote, entrada até 1h.', 'ATIVO', interval '1 day'),
    (100030, 100016, 100001, 'VIP',        250.00,  210.00, 1, 'VIP com open bar.', 'ATIVO', interval '3 days'),
    (100031, 100016, 100004, 'INTEIRA',    120.00,  100.00, 1, NULL, 'ATIVO', interval '5 hours'),
    -- Cidade das Luzes
    (100032, 100020, 100009, 'INTEIRA',    340.00,  300.00, 2, 'Plateia, fileira H, bem no centro.', 'ATIVO', interval '8 days'),
    (100033, 100020, 100002, 'MEIA',       170.00,  150.00, 2, 'Meia-entrada para maiores de 60 anos.', 'ATIVO', interval '2 days'),
    (100034, 100020, 100006, 'INTEIRA',    180.00,  180.00, 1, 'Balcão nobre.', 'ATIVO', interval '1 day'),
    -- Noite do Riso
    (100035, 100023, 100003, 'INTEIRA',    100.00,   80.00, 2, 'Mesa para dois, na frente do palco.', 'ATIVO', interval '1 day'),
    (100036, 100023, 100010, 'MEIA',        50.00,   50.00, 1, NULL, 'ATIVO', interval '4 hours'),
    (100037, 100023, 100005, 'INTEIRA',    100.00,   90.00, 2, NULL, 'ATIVO', interval '3 days'),
    -- Semifinal no Mineirão
    (100038, 100015, 100008, 'INTEIRA',    140.00,  120.00, 2, 'Setor amarelo superior.', 'ATIVO', interval '2 days'),
    (100039, 100015, 100004, 'VIP',        380.00,  350.00, 1, 'Camarote.', 'ATIVO', interval '1 day'),
    (100040, 100015, 100007, 'MEIA',        70.00,   70.00, 1, NULL, 'ATIVO', interval '7 hours'),
    -- Os Paralelos
    (100041, 100006, 100001, 'INTEIRA',    220.00,  190.00, 2, 'Plateia B, fileira 8.', 'ATIVO', interval '4 days'),
    (100042, 100006, 100005, 'INTEIRA',    220.00,  200.00, 1, NULL, 'ATIVO', interval '1 day'),
    -- Jazz no Parque
    (100043, 100007, 100009, 'INTEIRA',     90.00,   75.00, 2, 'Plateia interna.', 'ATIVO', interval '3 days'),
    (100044, 100007, 100002, 'MEIA',        45.00,   45.00, 1, NULL, 'ATIVO', interval '10 hours'),
    -- Forró
    (100045, 100008, 100010, 'INTEIRA',     80.00,   60.00, 3, 'Lote promocional.', 'ATIVO', interval '2 days'),
    (100046, 100008, 100006, 'INTEIRA',     80.00,   70.00, 1, NULL, 'ATIVO', interval '5 days'),
    -- Tributo aos Anos 90
    (100047, 100010, 100004, 'INTEIRA',    160.00,  130.00, 2, 'Pista.', 'ATIVO', interval '6 days'),
    (100048, 100010, 100003, 'MEIA',        80.00,   80.00, 1, NULL, 'ATIVO', interval '1 day'),
    -- Roda de samba: hoje, último ingresso
    (100049, 100011, 100007, 'INTEIRA',    140.00,  110.00, 1, 'É hoje e não vou conseguir ir.', 'ATIVO', interval '3 hours'),
    -- Basquete
    (100050, 100013, 100008, 'INTEIRA',     90.00,   80.00, 2, 'Arquibancada lateral.', 'ATIVO', interval '2 days'),
    (100051, 100013, 100001, 'VIP',        250.00,  220.00, 2, 'Cadeira de quadra, primeira fila.', 'ATIVO', interval '4 days'),
    -- Meia maratona
    (100052, 100014, 100005, 'INTEIRA',    180.00,  150.00, 1, 'Inscrição com kit (camiseta M). Transferência pelo site da organização.', 'ATIVO', interval '8 days'),
    -- Pôr do Sol
    (100053, 100003, 100002, 'INTEIRA',    280.00,  240.00, 2, NULL, 'ATIVO', interval '5 days'),
    (100054, 100003, 100009, 'VIP',        560.00,  500.00, 1, 'Deck VIP com vista para o mar.', 'ATIVO', interval '2 days'),
    -- Sunset Session
    (100055, 100017, 100006, 'INTEIRA',    150.00,  120.00, 2, NULL, 'ATIVO', interval '3 days'),
    (100056, 100017, 100010, 'VIP',        320.00,  300.00, 1, 'Bangalô VIP.', 'ATIVO', interval '20 hours'),
    -- Baile Universitário
    (100057, 100018, 100003, 'INTEIRA',     70.00,   60.00, 4, 'Lote de formandos.', 'ATIVO', interval '1 day'),
    (100058, 100018, 100007, 'MEIA',        35.00,   35.00, 1, NULL, 'ATIVO', interval '6 hours'),
    -- Open Bar Anos 2000
    (100059, 100019, 100004, 'INTEIRA',    130.00,  100.00, 2, 'Open bar até as 3h.', 'ATIVO', interval '4 days'),
    -- O Quebra-Nozes
    (100060, 100021, 100001, 'INTEIRA',    260.00,  240.00, 2, 'Plateia, fileira M.', 'ATIVO', interval '3 days'),
    (100061, 100021, 100008, 'VIP',        420.00,  400.00, 2, 'Frisa lateral, dois lugares.', 'ATIVO', interval '1 day'),
    -- A Última Sessão
    (100062, 100022, 100005, 'INTEIRA',    120.00,  100.00, 1, NULL, 'ATIVO', interval '6 days'),
    -- Sem Filtro
    (100063, 100024, 100009, 'INTEIRA',     90.00,   70.00, 2, NULL, 'ATIVO', interval '2 days'),
    (100064, 100024, 100006, 'MEIA',        45.00,   45.00, 1, NULL, 'ATIVO', interval '9 hours'),
    -- Circo Encantado
    (100065, 100025, 100002, 'INTEIRA',    110.00,   90.00, 3, 'A família desistiu; são três ingressos.', 'ATIVO', interval '2 days'),
    (100066, 100025, 100010, 'MEIA',        55.00,   50.00, 2, 'Meia-entrada para crianças até 12 anos.', 'ATIVO', interval '1 day'),
    -- A Floresta Mágica
    (100067, 100026, 100007, 'INTEIRA',     80.00,   70.00, 2, NULL, 'ATIVO', interval '3 days'),
    -- Orquestra no Lago
    (100068, 100027, 100003, 'INTEIRA',     60.00,   50.00, 2, 'Entrada com cadeira na plateia.', 'ATIVO', interval '5 days')
) AS v(id, evento, vendedor, tipo, original, preco, quantidade, descricao, status, ha)
ON CONFLICT (id) DO UPDATE SET
    event_id = EXCLUDED.event_id, seller_id = EXCLUDED.seller_id, ticket_type = EXCLUDED.ticket_type,
    original_price = EXCLUDED.original_price, price = EXCLUDED.price, quantity = EXCLUDED.quantity,
    description = EXCLUDED.description, status = EXCLUDED.status,
    created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at;
