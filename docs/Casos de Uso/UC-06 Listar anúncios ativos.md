---
tags: [caso-de-uso, marketplace]
endpoint: GET /api/listings
auth: público
---

# UC-06 — Listar anúncios ativos

**Ator:** qualquer pessoa, sem login · **Objetivo:** ver ingressos à venda. É a **vitrine**,
a tela mais importante do produto.

## Fluxo principal

1. Opcionalmente informa `?eventId=`.
2. Sistema busca anúncios com status `ATIVO` (do evento, se filtrado).
3. Responde **200** com a lista, cada item já com o [[Evento]] embutido e
   `sellerId` + `sellerName` + `sellerPictureUrl` (ausente quando a pessoa não tem foto).

## Regras

[[RN-008 Vitrine mostra apenas anúncios ativos]] · [[RN-005 Anúncio nasce ativo]]

## Dívidas

- **N+1 garantido**: `event` e `seller` são `EAGER`; N anúncios → consultas extras.
  Precisa de `JOIN FETCH` ou projeção. Dívida nº 6 em [[Dívidas Técnicas]].
- Sem paginação e sem ordenação definida — nem por preço, nem por data do evento.
- `eventId` inexistente devolve lista vazia, não 404. Aceitável, mas indistinguível
  de "evento sem anúncios".

## Privacidade

A resposta expõe `sellerId`, `sellerName` e a foto pública (`sellerPictureUrl`). **Não** expõe e-mail nem telefone — e é assim
que deve continuar até haver decisão sobre contato ([[RN-014 Plataforma não intermedia pagamento]]).

## Código

`ListingController.list` → `ListingService.listActive`.

## Testes

só ativos aparecem · filtro por evento · resposta não contém e-mail/telefone/senha ·
contagem de queries não cresce com o número de anúncios.

## Na v2 (2026-12-21)

Implementado. Vitrine **paginada**, numa consulta só por página (sem N+1 — ver
[[ADR-0004 Vitrine como modelo de leitura]]). Filtros somados: `eventId`, `city` exata e `q`,
que procura em nome do evento, cidade e categoria. Só anúncio **ativo de evento futuro**.
`GET /api/listings/cities` lista as cidades com anúncio na vitrine. A resposta traz
`createdAt` e nunca e-mail, telefone ou senha.

### Uma oferta por evento (2026-12-21)

`?onePerEvent=true` devolve só o anúncio mais barato de cada evento, e cada um leva
`eventOfferCount` — quantas ofertas ativas o evento tem, contando ele. É a grade da home:
três cards seguidos do mesmo evento faziam a vitrine parecer duplicada. A paginação e o
`totalElements` passam a contar eventos. Sem o parâmetro, a lista é a de sempre (é o que
a página do evento usa, com `eventId`). Fora da vitrine o campo não vem.
