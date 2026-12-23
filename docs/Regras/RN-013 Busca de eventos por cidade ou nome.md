---
tags: [regra-de-negocio, catalog, implementada]
contexto: Catalog
codigo: src/main/java/com/revende/backend/catalog/adapter/persistence/EventSearch.java
---

# RN-013 — Busca de eventos por cidade ou por palavras

> `GET /api/events?city=&q=&parceiro=`: os filtros **se somam**. `parceiro` é o slug da
> plataforma que emitiu o ingresso: o `/anunciar` escolhe a plataforma antes do evento. `q` procura cada palavra no nome,
> no local e na cidade do evento, **em qualquer ordem**, sem diferença de acento nem de caixa.
> Só evento que ainda não começou, paginado, por data e depois id — ou por relevância, com
> `?ordem=relevancia` ([[RN-016 Eventos mais relevantes primeiro]]).

## Comportamento exato

```
city     → igualdade, sem caixa          ("são paulo" acha "São Paulo"; "sao paulo" não)
parceiro → slug exato da plataforma      (slug desconhecido → lista vazia, não erro)
q      → cada palavra é um LIKE '%palavra%' na coluna `busca`, todas obrigatórias
         "sao paulo allianz" → o show no Allianz Parque, em São Paulo
         até 5 palavras; repetidas contam uma vez; %, _ e \ valem como texto
```

## Por quê

O `/anunciar` busca o evento enquanto a pessoa digita: ela lembra do artista, do lugar ou da
cidade, raramente do nome exato, e quase nunca digita acento no celular.

## Como fica rápida

- `busca` é uma coluna gerada (V14): `lower(sem_acento(name || venue || city))`, gravada na
  escrita, não calculada a cada leitura. `sem_acento` é um invólucro `IMMUTABLE` do `unaccent`,
  que o Postgres exige para usar em coluna gerada e em índice.
- Índice GIN de trigramas (`pg_trgm`) na coluna: `LIKE '%x%'` usa índice, coisa que B-tree não faz.
- **Uma condição por palavra**, e não `LIKE ALL (array)`: com condições separadas o Postgres
  combina o índice palavra a palavra (Bitmap Index Scan); com o array, lê a tabela inteira.
  Por isso o SQL é montado em `EventSearch`, com todo valor como parâmetro.
- Página incompleta já diz o total: a contagem só vai ao banco quando a página vem cheia.
- O front espera 300 ms depois da última tecla, só busca a partir de 2 letras, cancela a busca
  que ficou velha e guarda o que já buscou.

## Furos

- `city` ainda é igualdade com acento: a cidade vem do seletor, com a grafia do IBGE.

## Histórico

v1: `city` **ou** `name`, cidade com precedência, sem paginação. v2 (2026-12-21): somados,
paginado, só futuro. v3 (2026-12-23): `name` virou `q`, por palavras, sem acento, com índice; `parceiro` no mesmo dia.

Aplicada em [[UC-03 Listar eventos]].
