---
tags: [adr, marketplace, catalog, persistencia]
status: aceita
data: 2026-12-21
---

# ADR-0004 — Vitrine como modelo de leitura

**Status:** Aceita · **Data:** 2026-12-21

## Contexto

O anúncio é um agregado que referencia evento e vendedor **por id**
([[Desenho de Agregados]]). Mas a vitrine precisa mostrar, em cada anúncio, o evento
inteiro e o nome de quem vende — e filtrar por cidade e nome do evento.

Pelo caminho dos ports, isso seriam três idas ao banco por página (anúncios, eventos dos
anúncios, vendedores dos anúncios), e o filtro por cidade exigiria buscar antes os ids de
evento daquela cidade. Na v1, o `EAGER` resolvia o mesmo problema com N+1.

## Decisão

**Escrita pelo agregado; leitura por SQL.** O lado de escrita (`ListingRepositoryPort`)
carrega e grava só o `TicketListing`. O lado de leitura (`ListingQueryPort`) é uma consulta
nativa no adapter de persistência do marketplace, que junta `ticket_listings`, `events` e
`users` e devolve `ListingView` — uma página inteira em uma consulta, mais a contagem.

A aplicação não sabe que há junção: vê um port que devolve a visão pronta.

## Justificativa

A regra "contexto fala com contexto por port" protege **escrita** — quem pode mudar o quê.
Leitura não muda estado, e juntar tabelas é o que o banco faz melhor. Pagar três consultas
por página para preservar uma fronteira que a leitura não ameaça seria cerimônia
([[Hexagonal na prática]]).

Onde o marketplace precisa de uma **decisão** do catálogo — o evento existe? já começou? —
ele pergunta pelo port (`EventLookupPort`, implementado sobre o `GetEventUseCase`).

## Consequências

**Positivas:** vitrine sem N+1 por construção; filtro de cidade e termo no banco, com índice.

**Negativas:** o SQL da vitrine conhece o nome das colunas de `events` e `users`.
Renomear uma delas quebra a consulta — e só o teste de ponta a ponta contra Postgres
(`MarketplaceEndToEndTest`) percebe. Se os contextos virarem serviços separados, a leitura
vira projeção alimentada por evento.

**Detalhe de implementação:** filtro vazio vai como valor-sentinela (`0`, `''`), não nulo.
O Hibernate manda parâmetro nulo como `bytea`, e o Postgres recusa `lower(bytea)`.
