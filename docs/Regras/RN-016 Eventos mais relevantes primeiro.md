---
tags: [regra-de-negocio, catalog, implementada]
contexto: Catalog
codigo: src/main/java/com/revende/backend/catalog/adapter/persistence/EventSearch.java
---

# RN-016 — Eventos mais relevantes primeiro

> `GET /api/events?ordem=relevancia` põe primeiro o evento com **mais gente vendendo
> ingresso agora**, com peso maior para o que acontece logo. Sem `ordem`, a lista continua
> na ordem de data ([[RN-013 Busca de eventos por cidade ou nome]]).

## A conta

```
relevância = vendedores × 30 / (30 + dias até o evento)

vendedores = pessoas com anúncio ATIVO do evento (pessoa, não anúncio)
empate     → data do evento, depois id
```

| Evento | Vendedores | Dias | Relevância |
|---|---|---|---|
| Daqui a 3 dias | 1 | 3 | 0,91 |
| Daqui a 2 meses | 2 | 60 | 0,67 |
| Daqui a 1 mês, uma pessoa com 3 anúncios | 1 | 30 | 0,50 |
| Daqui a 2 dias, ninguém vendendo | 0 | 2 | 0 |

Daqui a um mês, o evento vale metade do que valeria hoje. Evento sem ninguém vendendo
vale zero e vai para o fim, na ordem de data: continua achável, só não é sugerido antes.

## Por quê

O campo de evento do `/anunciar` mostra sugestões antes de a pessoa digitar. As sugestões
são o evento que ela mais provavelmente veio anunciar, e para isso o único fato que temos
é onde já há gente vendendo. A data entra porque ingresso de show da semana que vem é o que
se revende agora; o de daqui a seis meses pode esperar.

- **Pessoa, e não anúncio**: quem divide o mesmo lote em dez anúncios não empurra o evento
  para cima. Dez pessoas vendendo é um evento procurado; uma pessoa com dez anúncios, não.
- **Só anúncio `ATIVO`** ([[RN-008 Vitrine mostra apenas anúncios ativos]]): vendido e
  cancelado não dizem nada sobre o que está à venda.
- **Nada de dado que não temos.** Visualização, busca e venda pela plataforma seriam sinais
  melhores, e nenhum existe ainda. Quando existirem, entram nesta conta, e esta nota muda.

## Onde mora

Na mesma consulta da busca (`EventSearch`), para paginar e somar com `city` e `q`: a
busca por palavras também pode pedir `ordem=relevancia`, e o `/anunciar` pede.

A consulta lê `ticket_listings`, tabela do [[Contexto Marketplace]], de dentro do
[[Contexto Catalog]]. É **leitura para ordenar**, num lugar só: o Catalog não depende de
classe do Marketplace. Passar a contagem por uma porta obrigaria a ordenar fora do banco, e
sem paginação.

`?ordem=` aceita `data` e `relevancia`, sem diferença de caixa; qualquer outro valor é 400.

## Furos

- A contagem de vendedores é feita a cada consulta, sobre todos os anúncios ativos (índice
  `idx_listings_status_event`). Serve para o catálogo de hoje; com milhares de anúncios,
  vira uma coluna mantida na escrita ou uma visão materializada.
- Não leva em conta a cidade de quem anuncia: quem mora em Recife pode revender ingresso
  de show em São Paulo.

## Histórico

v1 (2026-12-23): vendedores e proximidade da data.

Aplicada em [[UC-03 Listar eventos]].
