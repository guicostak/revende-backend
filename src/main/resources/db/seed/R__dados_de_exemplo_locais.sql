-- Dados de exemplo para desenvolvimento local. Só rodam com o perfil `local`
-- (application-local.yml); produção e testes nunca leem esta pasta.
--
-- As datas são relativas ao dia em que a base foi criada. Passados alguns meses os
-- eventos ficam no passado e somem da vitrine: recrie o volume do banco para renovar.
--
-- Ninguém entra como estes vendedores: a senha é o hash de um valor aleatório descartado.
-- Ids a partir de 9001 para não cruzar com contas criadas à mão. Dois com foto (Unsplash) e
-- dois sem, para a inicial aparecer no lugar.

INSERT INTO users (id, name, email, password_hash, status, email_verified, profile_picture_url, created_at, updated_at) VALUES
    (9001, 'Lucas Martins',  'lucas.exemplo@revende.local',    '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '400 days', now()),
    (9002, 'Mariana Costa',  'mariana.exemplo@revende.local',  '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=160&h=160&fit=crop&crop=faces&q=80', now() - interval '210 days', now()),
    (9003, 'Rafael Souza',   'rafael.exemplo@revende.local',   '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, NULL, now() - interval '35 days',  now()),
    (9004, 'Beatriz Lima',   'beatriz.exemplo@revende.local',  '{bcrypt}$2y$10$RxV3TWDFnc40bWSkxIeKEODoY5I8iVQuHOBtKP5ZnnYsxWDYSlRPC', 'ACTIVE', TRUE, NULL, now() - interval '90 days',  now())
ON CONFLICT (id) DO UPDATE SET profile_picture_url = EXCLUDED.profile_picture_url;

-- Conta para testar o site à mão no ambiente local — a única deste arquivo com senha conhecida
-- (está no README). Sem foto, para mostrar a inicial no menu da conta. Só existe no perfil
-- `local`: esta pasta nunca roda no Render nem nos testes.
INSERT INTO users (id, name, email, password_hash, status, email_verified, created_at, updated_at) VALUES
    (9005, 'Teste Revende', 'teste@revende.local', '{bcrypt}$2y$10$17aaye.MyoEx7.2HXfvdxebXuBIIr.yu02I655y9WKKddvgO9fmU2', 'ACTIVE', TRUE, now(), now())
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name;

-- Dia de hoje em São Paulo, à meia-noite: a base para "daqui a N dias, às HH:MM".
WITH base AS (SELECT date_trunc('day', now() AT TIME ZONE 'America/Sao_Paulo') AS dia)
INSERT INTO events (id, name, description, starts_at, venue, city, category, categoria_id, image_url, created_by, created_at)
SELECT v.id, v.name, v.description,
       (base.dia + v.quando) AT TIME ZONE 'America/Sao_Paulo',
       v.venue, v.city, c.nome, c.id, v.image_url, 9001, now()
FROM base, (VALUES
    (9001, 'Festival Sons do Verão', 'Dois palcos, doze atrações e pôr do sol no autódromo. Abertura dos portões às 14h.',
           interval '1 day 16 hours', 'Autódromo de Interlagos', 'São Paulo', 'festivais', 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=1600&q=80&auto=format&fit=crop'),
    (9002, 'Noite de Rock Nacional', 'Três bandas que marcaram os anos 2000 dividem o palco numa noite só.',
           interval '3 days 21 hours', 'Jeunesse Arena', 'Rio de Janeiro', 'shows', 'https://images.unsplash.com/photo-1459749411175-04bf5292ceea?w=1600&q=80&auto=format&fit=crop'),
    (9003, 'Samba de Roda na Lapa', NULL,
           interval '6 days 22 hours', 'Circo Voador', 'Rio de Janeiro', 'shows', NULL),
    (9004, 'Turnê Acústica Lua Nova', 'Voz, violão e as canções do disco novo, num formato intimista.',
           interval '12 days 20 hours', 'Sesc Palladium', 'Belo Horizonte', 'shows', 'https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=1600&q=80&auto=format&fit=crop'),
    (9005, 'O Fantasma do Teatro', 'Musical com orquestra ao vivo. Classificação 12 anos.',
           interval '20 days 20 hours 30 minutes', 'Teatro Renault', 'São Paulo', 'teatro', 'https://images.unsplash.com/photo-1503095396549-807759245b35?w=1600&q=80&auto=format&fit=crop'),
    (9006, 'Eletrônica ao Amanhecer', 'Seis horas de pista, do pôr do sol ao nascer do sol.',
           interval '27 days 23 hours', 'Arena Jurerê', 'Florianópolis', 'festas', 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=1600&q=80&auto=format&fit=crop'),
    (9007, 'Rindo da Crise', 'Stand-up com quatro comediantes. Contém palavrões.',
           interval '40 days 20 hours', 'Teatro Guaíra', 'Curitiba', 'stand-up', NULL),
    (9008, 'Trilhas de Cinema', 'Orquestra sinfônica interpreta trilhas sonoras clássicas do cinema.',
           interval '55 days 19 hours', 'Sala São Paulo', 'São Paulo', 'shows', NULL),
    (9009, 'Festival de Inverno', 'Evento que já passou: tem anúncio, mas não pode aparecer na vitrine.',
           interval '-10 days 18 hours', 'Parque Villa-Lobos', 'São Paulo', 'festivais', 'https://images.unsplash.com/photo-1540039155733-5bb30b53aa14?w=1600&q=80&auto=format&fit=crop')
) AS v(id, name, description, quando, venue, city, categoria, image_url)
JOIN categorias c ON c.slug = v.categoria
ON CONFLICT (id) DO NOTHING;

-- Cada evento de exemplo sai por uma das plataformas da lista de esboço (V11), em rodízio pelo id.
UPDATE events e
SET parceiro_id = p.id
FROM parceiros p
WHERE e.id BETWEEN 9001 AND 9999
  AND p.slug = (ARRAY['sympla', 'eventim', 'ticketmaster', 'ingresso-com', 'ingresse',
                      'bilheteria-digital', 'blueticket', 'uhuu'])[1 + e.id % 8];

-- Tipos de ingresso de cada evento de exemplo: a lista é do evento (V13), e cada anúncio aponta
-- para um deles pelo nome. A tabela temporária serve duas vezes: para gravar os tipos e para
-- apagar os que sobraram de uma versão anterior deste arquivo (ou os Inteira/Meia-entrada que
-- a V13 criou), desde que nenhum anúncio de verdade os use.
DROP TABLE IF EXISTS tipos_exemplo;
CREATE TEMPORARY TABLE tipos_exemplo (event_id BIGINT, nome VARCHAR(80), meia_entrada BOOLEAN, ordem INTEGER);
INSERT INTO tipos_exemplo (event_id, nome, meia_entrada, ordem) VALUES
    (9001, 'Pista', FALSE, 1),
    (9001, 'Pista — Meia-entrada', TRUE, 2),
    (9001, 'Pista Premium', FALSE, 3),
    (9001, 'Área VIP', FALSE, 4),
    (9001, 'Backstage', FALSE, 5),
    (9002, 'Pista', FALSE, 1),
    (9002, 'Pista — Meia-entrada', TRUE, 2),
    (9002, 'Pista Premium', FALSE, 3),
    (9002, 'Cadeira Superior', FALSE, 4),
    (9002, 'Camarote', FALSE, 5),
    (9003, 'Pista', FALSE, 1),
    (9003, 'Pista — Meia-entrada', TRUE, 2),
    (9003, 'Pista Premium', FALSE, 3),
    (9003, 'Cadeira Superior', FALSE, 4),
    (9003, 'Camarote', FALSE, 5),
    (9004, 'Plateia', FALSE, 1),
    (9004, 'Plateia — Meia-entrada', TRUE, 2),
    (9004, 'Balcão', FALSE, 3),
    (9005, 'Plateia', FALSE, 1),
    (9005, 'Plateia — Meia-entrada', TRUE, 2),
    (9005, 'Balcão', FALSE, 3),
    (9005, 'Frisa', FALSE, 4),
    (9006, 'Pista', FALSE, 1),
    (9006, 'Pista — Meia-entrada', TRUE, 2),
    (9006, 'Área VIP', FALSE, 3),
    (9007, 'Plateia', FALSE, 1),
    (9007, 'Plateia — Meia-entrada', TRUE, 2),
    (9007, 'Mesa na frente do palco', FALSE, 3),
    (9008, 'Plateia', FALSE, 1),
    (9008, 'Plateia — Meia-entrada', TRUE, 2),
    (9008, 'Balcão', FALSE, 3),
    (9009, 'Pista', FALSE, 1),
    (9009, 'Pista — Meia-entrada', TRUE, 2),
    (9009, 'Pista Premium', FALSE, 3),
    (9009, 'Área VIP', FALSE, 4),
    (9009, 'Backstage', FALSE, 5);

INSERT INTO tipos_de_ingresso (event_id, nome, meia_entrada, ordem)
SELECT d.event_id, d.nome, d.meia_entrada, d.ordem
FROM tipos_exemplo d
JOIN events e ON e.id = d.event_id
ON CONFLICT (event_id, nome) DO UPDATE SET meia_entrada = EXCLUDED.meia_entrada, ordem = EXCLUDED.ordem;

INSERT INTO ticket_listings
    (id, event_id, seller_id, tipo_de_ingresso_id, original_price, price, quantity, description, status, created_at, updated_at)
SELECT v.id, v.evento, v.vendedor, t.id, v.original, v.preco, v.quantidade, v.descricao, v.status, v.criado, v.atualizado
FROM (VALUES
    (9001, 9001, 9002, 'Pista',   480.00, 390.00, 1, 'Pista, dia único. Não vou conseguir ir por causa do trabalho.', 'ATIVO', now() - interval '2 days', now()),
    (9002, 9001, 9003, 'Pista — Meia-entrada',      240.00, 240.00, 2, 'Meia-entrada: quem for usar precisa ter direito ao benefício.', 'ATIVO', now() - interval '5 hours', now()),
    (9003, 9001, 9004, 'Área VIP',       950.00, 820.00, 2, 'Área VIP com open bar. Transfiro pelo app oficial.', 'ATIVO', now() - interval '1 day', now()),
    (9004, 9002, 9001, 'Pista',   320.00, 260.00, 3, NULL, 'ATIVO', now() - interval '3 days', now()),
    (9005, 9002, 9002, 'Pista Premium',   320.00, 300.00, 1, 'Pista premium.', 'ATIVO', now() - interval '20 hours', now()),
    (9006, 9003, 9004, 'Pista',    90.00,  70.00, 2, NULL, 'ATIVO', now() - interval '4 days', now()),
    (9007, 9004, 9001, 'Plateia',   180.00, 150.00, 2, 'Plateia, fileira F.', 'ATIVO', now() - interval '6 days', now()),
    (9008, 9005, 9003, 'Plateia',   290.00, 290.00, 4, 'Plateia central. Vendo os quatro juntos ou separados.', 'ATIVO', now() - interval '8 days', now()),
    (9009, 9005, 9002, 'Plateia — Meia-entrada',      145.00, 120.00, 1, NULL, 'ATIVO', now() - interval '12 hours', now()),
    (9010, 9006, 9004, 'Pista',   220.00, 150.00, 2, 'Segundo lote.', 'ATIVO', now() - interval '2 days', now()),
    (9011, 9007, 9001, 'Plateia',   120.00, 100.00, 2, NULL, 'ATIVO', now() - interval '9 days', now()),
    (9012, 9008, 9002, 'Plateia',   200.00, 180.00, 2, 'Balcão, visão completa do palco.', 'ATIVO', now() - interval '1 day', now()),
    (9013, 9002, 9003, 'Pista',   320.00, 280.00, 1, NULL, 'VENDIDO', now() - interval '10 days', now()),
    (9014, 9004, 9004, 'Balcão',       400.00, 350.00, 1, NULL, 'CANCELADO', now() - interval '7 days', now()),
    (9015, 9009, 9001, 'Pista',   150.00, 120.00, 2, NULL, 'ATIVO', now() - interval '15 days', now())
) AS v(id, evento, vendedor, tipo, original, preco, quantidade, descricao, status, criado, atualizado)
JOIN tipos_de_ingresso t ON t.event_id = v.evento AND t.nome = v.tipo
-- Anúncio que já existe passa para o tipo novo; o resto dele fica como está.
ON CONFLICT (id) DO UPDATE SET tipo_de_ingresso_id = EXCLUDED.tipo_de_ingresso_id;

DELETE FROM tipos_de_ingresso t
WHERE t.event_id BETWEEN 9001 AND 9999
  AND NOT EXISTS (SELECT 1 FROM tipos_exemplo d WHERE d.event_id = t.event_id AND d.nome = t.nome)
  AND NOT EXISTS (SELECT 1 FROM ticket_listings l WHERE l.tipo_de_ingresso_id = t.id);

DROP TABLE tipos_exemplo;
