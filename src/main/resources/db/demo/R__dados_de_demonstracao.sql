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
-- events (os tipos de ingresso vão junto) e users, nesta ordem.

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

-- Tipos de ingresso de cada evento fictício: a lista é do evento (V13), e cada anúncio aponta
-- para um deles pelo nome. A tabela temporária serve duas vezes: para gravar os tipos e para
-- apagar os que sobraram de uma versão anterior deste arquivo (ou os Inteira/Meia-entrada que
-- a V13 criou), desde que nenhum anúncio de verdade os use.
DROP TABLE IF EXISTS tipos_demo;
CREATE TEMPORARY TABLE tipos_demo (event_id BIGINT, nome VARCHAR(80), meia_entrada BOOLEAN, ordem INTEGER);
INSERT INTO tipos_demo (event_id, nome, meia_entrada, ordem) VALUES
    (100001, 'Pista', FALSE, 1),
    (100001, 'Pista — Meia-entrada', TRUE, 2),
    (100001, 'Pista Premium', FALSE, 3),
    (100001, 'Área VIP', FALSE, 4),
    (100001, 'Backstage', FALSE, 5),
    (100002, 'Pista', FALSE, 1),
    (100002, 'Pista — Meia-entrada', TRUE, 2),
    (100002, 'Pista Premium', FALSE, 3),
    (100002, 'Área VIP', FALSE, 4),
    (100002, 'Backstage', FALSE, 5),
    (100003, 'Pista', FALSE, 1),
    (100003, 'Pista — Meia-entrada', TRUE, 2),
    (100003, 'Pista Premium', FALSE, 3),
    (100003, 'Área VIP', FALSE, 4),
    (100003, 'Backstage', FALSE, 5),
    (100004, 'Pista', FALSE, 1),
    (100004, 'Pista — Meia-entrada', TRUE, 2),
    (100004, 'Pista Premium', FALSE, 3),
    (100004, 'Cadeira Superior', FALSE, 4),
    (100004, 'Camarote', FALSE, 5),
    (100005, 'Pista', FALSE, 1),
    (100005, 'Pista — Meia-entrada', TRUE, 2),
    (100005, 'Pista Premium', FALSE, 3),
    (100005, 'Cadeira Superior', FALSE, 4),
    (100005, 'Camarote', FALSE, 5),
    (100006, 'Pista', FALSE, 1),
    (100006, 'Pista — Meia-entrada', TRUE, 2),
    (100006, 'Pista Premium', FALSE, 3),
    (100006, 'Cadeira Superior', FALSE, 4),
    (100006, 'Camarote', FALSE, 5),
    (100007, 'Pista', FALSE, 1),
    (100007, 'Pista — Meia-entrada', TRUE, 2),
    (100007, 'Pista Premium', FALSE, 3),
    (100007, 'Cadeira Superior', FALSE, 4),
    (100007, 'Camarote', FALSE, 5),
    (100008, 'Pista', FALSE, 1),
    (100008, 'Pista — Meia-entrada', TRUE, 2),
    (100008, 'Pista Premium', FALSE, 3),
    (100008, 'Cadeira Superior', FALSE, 4),
    (100008, 'Camarote', FALSE, 5),
    (100009, 'Pista', FALSE, 1),
    (100009, 'Pista — Meia-entrada', TRUE, 2),
    (100009, 'Pista Premium', FALSE, 3),
    (100009, 'Cadeira Superior', FALSE, 4),
    (100009, 'Camarote', FALSE, 5),
    (100010, 'Pista', FALSE, 1),
    (100010, 'Pista — Meia-entrada', TRUE, 2),
    (100010, 'Pista Premium', FALSE, 3),
    (100010, 'Cadeira Superior', FALSE, 4),
    (100010, 'Camarote', FALSE, 5),
    (100011, 'Pista', FALSE, 1),
    (100011, 'Pista — Meia-entrada', TRUE, 2),
    (100011, 'Pista Premium', FALSE, 3),
    (100011, 'Cadeira Superior', FALSE, 4),
    (100011, 'Camarote', FALSE, 5),
    (100012, 'Arquibancada', FALSE, 1),
    (100012, 'Arquibancada — Meia-entrada', TRUE, 2),
    (100012, 'Cadeira Inferior', FALSE, 3),
    (100012, 'Camarote', FALSE, 4),
    (100013, 'Arquibancada', FALSE, 1),
    (100013, 'Arquibancada — Meia-entrada', TRUE, 2),
    (100013, 'Cadeira de quadra', FALSE, 3),
    (100014, 'Inscrição com kit', FALSE, 1),
    (100014, 'Inscrição sem kit', FALSE, 2),
    (100015, 'Arquibancada', FALSE, 1),
    (100015, 'Arquibancada — Meia-entrada', TRUE, 2),
    (100015, 'Cadeira Inferior', FALSE, 3),
    (100015, 'Camarote', FALSE, 4),
    (100016, 'Pista', FALSE, 1),
    (100016, 'Pista — Meia-entrada', TRUE, 2),
    (100016, 'Área VIP', FALSE, 3),
    (100017, 'Pista', FALSE, 1),
    (100017, 'Pista — Meia-entrada', TRUE, 2),
    (100017, 'Área VIP', FALSE, 3),
    (100018, 'Pista', FALSE, 1),
    (100018, 'Pista — Meia-entrada', TRUE, 2),
    (100018, 'Área VIP', FALSE, 3),
    (100019, 'Pista', FALSE, 1),
    (100019, 'Pista — Meia-entrada', TRUE, 2),
    (100019, 'Área VIP', FALSE, 3),
    (100020, 'Plateia', FALSE, 1),
    (100020, 'Plateia — Meia-entrada', TRUE, 2),
    (100020, 'Balcão', FALSE, 3),
    (100020, 'Frisa', FALSE, 4),
    (100021, 'Plateia', FALSE, 1),
    (100021, 'Plateia — Meia-entrada', TRUE, 2),
    (100021, 'Balcão', FALSE, 3),
    (100021, 'Frisa', FALSE, 4),
    (100022, 'Plateia', FALSE, 1),
    (100022, 'Plateia — Meia-entrada', TRUE, 2),
    (100022, 'Balcão', FALSE, 3),
    (100022, 'Frisa', FALSE, 4),
    (100023, 'Plateia', FALSE, 1),
    (100023, 'Plateia — Meia-entrada', TRUE, 2),
    (100023, 'Mesa na frente do palco', FALSE, 3),
    (100024, 'Plateia', FALSE, 1),
    (100024, 'Plateia — Meia-entrada', TRUE, 2),
    (100024, 'Mesa na frente do palco', FALSE, 3),
    (100025, 'Inteira', FALSE, 1),
    (100025, 'Meia-entrada', TRUE, 2),
    (100026, 'Inteira', FALSE, 1),
    (100026, 'Meia-entrada', TRUE, 2),
    (100027, 'Pista', FALSE, 1),
    (100027, 'Pista — Meia-entrada', TRUE, 2),
    (100027, 'Pista Premium', FALSE, 3),
    (100027, 'Cadeira Superior', FALSE, 4),
    (100027, 'Camarote', FALSE, 5);

INSERT INTO tipos_de_ingresso (event_id, nome, meia_entrada, ordem)
SELECT d.event_id, d.nome, d.meia_entrada, d.ordem
FROM tipos_demo d
JOIN events e ON e.id = d.event_id
ON CONFLICT (event_id, nome) DO UPDATE SET meia_entrada = EXCLUDED.meia_entrada, ordem = EXCLUDED.ordem;

-- O JOIN pelo nome do tipo: anúncio com tipo que o evento não vende não entra. A lista acima
-- e a dos anúncios andam juntas.
INSERT INTO ticket_listings
    (id, event_id, seller_id, tipo_de_ingresso_id, original_price, price, quantity, description, status, created_at, updated_at)
SELECT v.id, v.evento, v.vendedor, t.id, v.original, v.preco, v.quantidade, v.descricao, v.status,
       now() - v.ha, now() - v.ha
FROM (VALUES
    -- Festival Maré Alta: seis ofertas, o carro-chefe do carrossel
    (100001, 100001, 100002, 'Pista',    690.00,  590.00, 2, 'Pista. Viagem de trabalho caiu bem na data do festival.', 'ATIVO', interval '2 days'),
    (100002, 100001, 100005, 'Pista — Meia-entrada',       345.00,  345.00, 1, 'Meia-entrada estudante: quem usar precisa apresentar a carteirinha na entrada.', 'ATIVO', interval '6 hours'),
    (100003, 100001, 100008, 'Área VIP',       1490.00, 1290.00, 2, 'Área VIP com open bar e banheiro exclusivo. Transfiro pelo app oficial.', 'ATIVO', interval '1 day'),
    (100004, 100001, 100003, 'Pista',    690.00,  640.00, 1, 'Pista, comprei no primeiro lote.', 'ATIVO', interval '3 days'),
    (100005, 100001, 100010, 'Pista',    690.00,  520.00, 4, 'O grupo desistiu. Vendo os quatro juntos ou separados.', 'ATIVO', interval '40 minutes'),
    (100006, 100001, 100006, 'Backstage', 2200.00, 1900.00, 1, 'Credencial backstage com acesso à área de convidados.', 'ATIVO', interval '5 days'),
    (100007, 100001, 100001, 'Pista',    690.00,  600.00, 1, NULL, 'VENDIDO', interval '9 days'),
    -- Vento Norte
    (100008, 100004, 100001, 'Pista',    380.00,  350.00, 2, 'Pista comum. Faço a troca de titularidade pelo site da bilheteria.', 'ATIVO', interval '4 days'),
    (100009, 100004, 100004, 'Pista Premium',        780.00,  700.00, 2, 'Pista premium, pertinho do palco.', 'ATIVO', interval '20 hours'),
    (100010, 100004, 100007, 'Pista — Meia-entrada',       190.00,  190.00, 1, 'Meia-entrada de professor.', 'ATIVO', interval '2 hours'),
    (100011, 100004, 100009, 'Cadeira Superior',    290.00,  250.00, 3, 'Cadeira superior, setor Oeste. Três lugares lado a lado.', 'ATIVO', interval '2 days'),
    (100012, 100004, 100002, 'Pista',    380.00,  330.00, 1, 'Fiquei sem companhia para o show.', 'ATIVO', interval '7 days'),
    (100013, 100004, 100006, 'Pista',    380.00,  340.00, 1, NULL, 'CANCELADO', interval '10 days'),
    -- Marina Sol
    (100014, 100005, 100003, 'Pista',    260.00,  220.00, 2, 'Pista. Mudei de cidade e não consigo mais ir.', 'ATIVO', interval '3 days'),
    (100015, 100005, 100008, 'Camarote',        520.00,  480.00, 2, 'Camarote com vista lateral do palco.', 'ATIVO', interval '1 day'),
    (100016, 100005, 100005, 'Pista',    260.00,  260.00, 1, NULL, 'ATIVO', interval '11 hours'),
    (100017, 100005, 100009, 'Pista — Meia-entrada',       130.00,  110.00, 2, 'Meia-entrada: precisa levar o comprovante do benefício.', 'ATIVO', interval '6 days'),
    -- Rota Sertaneja
    (100018, 100002, 100004, 'Pista',    220.00,  180.00, 3, 'Pista. Os três vieram num combo.', 'ATIVO', interval '5 days'),
    (100019, 100002, 100001, 'Área VIP',        450.00,  400.00, 2, 'Área VIP com open bar.', 'ATIVO', interval '2 days'),
    (100020, 100002, 100007, 'Pista',    220.00,  200.00, 1, NULL, 'ATIVO', interval '9 hours'),
    (100021, 100002, 100010, 'Pista — Meia-entrada',       110.00,   95.00, 2, 'Meia-entrada estudante.', 'ATIVO', interval '1 day'),
    -- Clássico no Maracanã
    (100022, 100012, 100006, 'Arquibancada',    120.00,  100.00, 2, 'Setor Norte, arquibancada.', 'ATIVO', interval '1 day'),
    (100023, 100012, 100002, 'Cadeira Inferior',    220.00,  200.00, 1, 'Leste inferior, cadeira numerada.', 'ATIVO', interval '3 hours'),
    (100024, 100012, 100009, 'Camarote',        480.00,  420.00, 2, 'Camarote com buffet e estacionamento.', 'ATIVO', interval '2 days'),
    (100025, 100012, 100003, 'Arquibancada — Meia-entrada',        60.00,   60.00, 4, 'Meia-entrada. Vendo os quatro juntos.', 'ATIVO', interval '4 days'),
    -- Axé na Arena
    (100026, 100009, 100005, 'Pista',    180.00,  150.00, 2, 'Pista, lote promocional.', 'ATIVO', interval '6 days'),
    (100027, 100009, 100008, 'Pista Premium',        360.00,  320.00, 1, 'Camarote com open bar.', 'ATIVO', interval '2 days'),
    (100028, 100009, 100010, 'Pista',    180.00,  170.00, 2, NULL, 'ATIVO', interval '15 hours'),
    -- Festa Neon
    (100029, 100016, 100007, 'Pista',    120.00,   90.00, 2, 'Segundo lote, entrada até 1h.', 'ATIVO', interval '1 day'),
    (100030, 100016, 100001, 'Área VIP',        250.00,  210.00, 1, 'VIP com open bar.', 'ATIVO', interval '3 days'),
    (100031, 100016, 100004, 'Pista',    120.00,  100.00, 1, NULL, 'ATIVO', interval '5 hours'),
    -- Cidade das Luzes
    (100032, 100020, 100009, 'Plateia',    340.00,  300.00, 2, 'Plateia, fileira H, bem no centro.', 'ATIVO', interval '8 days'),
    (100033, 100020, 100002, 'Plateia — Meia-entrada',       170.00,  150.00, 2, 'Meia-entrada para maiores de 60 anos.', 'ATIVO', interval '2 days'),
    (100034, 100020, 100006, 'Balcão',    180.00,  180.00, 1, 'Balcão nobre.', 'ATIVO', interval '1 day'),
    -- Noite do Riso
    (100035, 100023, 100003, 'Mesa na frente do palco',    100.00,   80.00, 2, 'Mesa para dois, na frente do palco.', 'ATIVO', interval '1 day'),
    (100036, 100023, 100010, 'Plateia — Meia-entrada',        50.00,   50.00, 1, NULL, 'ATIVO', interval '4 hours'),
    (100037, 100023, 100005, 'Plateia',    100.00,   90.00, 2, NULL, 'ATIVO', interval '3 days'),
    -- Semifinal no Mineirão
    (100038, 100015, 100008, 'Arquibancada',    140.00,  120.00, 2, 'Setor amarelo superior.', 'ATIVO', interval '2 days'),
    (100039, 100015, 100004, 'Camarote',        380.00,  350.00, 1, 'Camarote.', 'ATIVO', interval '1 day'),
    (100040, 100015, 100007, 'Arquibancada — Meia-entrada',        70.00,   70.00, 1, NULL, 'ATIVO', interval '7 hours'),
    -- Os Paralelos
    (100041, 100006, 100001, 'Pista',    220.00,  190.00, 2, 'Plateia B, fileira 8.', 'ATIVO', interval '4 days'),
    (100042, 100006, 100005, 'Pista',    220.00,  200.00, 1, NULL, 'ATIVO', interval '1 day'),
    -- Jazz no Parque
    (100043, 100007, 100009, 'Pista',     90.00,   75.00, 2, 'Plateia interna.', 'ATIVO', interval '3 days'),
    (100044, 100007, 100002, 'Pista — Meia-entrada',        45.00,   45.00, 1, NULL, 'ATIVO', interval '10 hours'),
    -- Forró
    (100045, 100008, 100010, 'Pista',     80.00,   60.00, 3, 'Lote promocional.', 'ATIVO', interval '2 days'),
    (100046, 100008, 100006, 'Pista',     80.00,   70.00, 1, NULL, 'ATIVO', interval '5 days'),
    -- Tributo aos Anos 90
    (100047, 100010, 100004, 'Pista',    160.00,  130.00, 2, 'Pista.', 'ATIVO', interval '6 days'),
    (100048, 100010, 100003, 'Pista — Meia-entrada',        80.00,   80.00, 1, NULL, 'ATIVO', interval '1 day'),
    -- Roda de samba: hoje, último ingresso
    (100049, 100011, 100007, 'Pista',    140.00,  110.00, 1, 'É hoje e não vou conseguir ir.', 'ATIVO', interval '3 hours'),
    -- Basquete
    (100050, 100013, 100008, 'Arquibancada',     90.00,   80.00, 2, 'Arquibancada lateral.', 'ATIVO', interval '2 days'),
    (100051, 100013, 100001, 'Cadeira de quadra',        250.00,  220.00, 2, 'Cadeira de quadra, primeira fila.', 'ATIVO', interval '4 days'),
    -- Meia maratona
    (100052, 100014, 100005, 'Inscrição com kit',    180.00,  150.00, 1, 'Inscrição com kit (camiseta M). Transferência pelo site da organização.', 'ATIVO', interval '8 days'),
    -- Pôr do Sol
    (100053, 100003, 100002, 'Pista',    280.00,  240.00, 2, NULL, 'ATIVO', interval '5 days'),
    (100054, 100003, 100009, 'Área VIP',        560.00,  500.00, 1, 'Deck VIP com vista para o mar.', 'ATIVO', interval '2 days'),
    -- Sunset Session
    (100055, 100017, 100006, 'Pista',    150.00,  120.00, 2, NULL, 'ATIVO', interval '3 days'),
    (100056, 100017, 100010, 'Área VIP',        320.00,  300.00, 1, 'Bangalô VIP.', 'ATIVO', interval '20 hours'),
    -- Baile Universitário
    (100057, 100018, 100003, 'Pista',     70.00,   60.00, 4, 'Lote de formandos.', 'ATIVO', interval '1 day'),
    (100058, 100018, 100007, 'Pista — Meia-entrada',        35.00,   35.00, 1, NULL, 'ATIVO', interval '6 hours'),
    -- Open Bar Anos 2000
    (100059, 100019, 100004, 'Pista',    130.00,  100.00, 2, 'Open bar até as 3h.', 'ATIVO', interval '4 days'),
    -- O Quebra-Nozes
    (100060, 100021, 100001, 'Plateia',    260.00,  240.00, 2, 'Plateia, fileira M.', 'ATIVO', interval '3 days'),
    (100061, 100021, 100008, 'Frisa',        420.00,  400.00, 2, 'Frisa lateral, dois lugares.', 'ATIVO', interval '1 day'),
    -- A Última Sessão
    (100062, 100022, 100005, 'Plateia',    120.00,  100.00, 1, NULL, 'ATIVO', interval '6 days'),
    -- Sem Filtro
    (100063, 100024, 100009, 'Plateia',     90.00,   70.00, 2, NULL, 'ATIVO', interval '2 days'),
    (100064, 100024, 100006, 'Plateia — Meia-entrada',        45.00,   45.00, 1, NULL, 'ATIVO', interval '9 hours'),
    -- Circo Encantado
    (100065, 100025, 100002, 'Inteira',    110.00,   90.00, 3, 'A família desistiu; são três ingressos.', 'ATIVO', interval '2 days'),
    (100066, 100025, 100010, 'Meia-entrada',        55.00,   50.00, 2, 'Meia-entrada para crianças até 12 anos.', 'ATIVO', interval '1 day'),
    -- A Floresta Mágica
    (100067, 100026, 100007, 'Inteira',     80.00,   70.00, 2, NULL, 'ATIVO', interval '3 days'),
    -- Orquestra no Lago
    (100068, 100027, 100003, 'Pista',     60.00,   50.00, 2, 'Entrada com cadeira na plateia.', 'ATIVO', interval '5 days')
) AS v(id, evento, vendedor, tipo, original, preco, quantidade, descricao, status, ha)
JOIN tipos_de_ingresso t ON t.event_id = v.evento AND t.nome = v.tipo
ON CONFLICT (id) DO UPDATE SET
    event_id = EXCLUDED.event_id, seller_id = EXCLUDED.seller_id, tipo_de_ingresso_id = EXCLUDED.tipo_de_ingresso_id,
    original_price = EXCLUDED.original_price, price = EXCLUDED.price, quantity = EXCLUDED.quantity,
    description = EXCLUDED.description, status = EXCLUDED.status,
    created_at = EXCLUDED.created_at, updated_at = EXCLUDED.updated_at;

DELETE FROM tipos_de_ingresso t
WHERE t.event_id >= 100001
  AND NOT EXISTS (SELECT 1 FROM tipos_demo d WHERE d.event_id = t.event_id AND d.nome = t.nome)
  AND NOT EXISTS (SELECT 1 FROM ticket_listings l WHERE l.tipo_de_ingresso_id = t.id);

DROP TABLE tipos_demo;
