---
tags: [dominio, referencia, catalog]
contexto: Catalog
codigo: src/main/java/com/revende/backend/catalog/entity/Categoria.java
---

# Categoria

Tipo de evento que o comprador usa para navegar: Shows, Festivais, Teatro... Contexto:
[[Contexto Catalog]].

É **dado de referência**, não agregado com ciclo de vida: a lista é curada pelo produto e
muda por migração (`V6__cria_categorias.sql`, revista na `V8`), nunca por endpoint. Lista fechada é o que
torna a navegação previsível — texto livre gera "Show", "Shows" e "show" como três coisas.

## Atributos

| Campo | Tipo | Nota |
|---|---|---|
| `id` | Long | interno; não sai na API |
| `slug` | String(40), único | identidade pública: vai para a URL (`/eventos/shows`) e é o que o front envia. Formato `a-z0-9` com hífen, garantido por `CHECK` |
| `nome` | String(40), único | rótulo exibido |
| `ordemExibicao` | Integer > 0 | ordem dos chips na vitrine; de 10 em 10 para caber uma nova no meio sem renumerar |

## Lista atual

Shows · Festivais · Esportes · Festas · Teatro e espetáculos · Stand-up · Infantil e família

Revista em 2026-12-22 (`V8__revisa_lista_de_categorias.sql`) contra Sympla, Eventim e
Ingresso.com. O critério de quem entra:

1. **Aparece em quase todos.** É a palavra que o comprador já procura.
2. **Tem revenda entre pessoas.** Ingresso com data, lugar limitado e que esgota.

Por isso saiu **Concertos**: não é categoria em nenhum deles (a Eventim põe em "Shows &
Música"); o evento foi para Shows. E ficaram de fora, de propósito, categorias que esses
sites têm mas onde ninguém revende: grátis, cursos e workshops, congressos, passeios,
exposições.

**Carnaval e Réveillon** são a maior revenda sazonal do país (abadá, camarote), mas não são
categoria: um camarote é uma festa. A Sympla trata os dois como *coleção* — uma vitrine de
época que junta eventos de várias categorias. Se entrar, entra como coleção, não aqui.

## API

`GET /api/categorias` — público, `Cache-Control: max-age=3600`. Devolve `[{ slug, nome }]`
na ordem de exibição.

`GET /api/listings?categoria=<slug>` — a vitrine filtrada pela categoria do evento, pela chave
(`events.categoria_id`), não pelo texto: um evento antigo gravado como "Comédia" aparece em
`stand-up`. Slug que não existe devolve a vitrine vazia, não erro — é um link, e link velho
não deve quebrar a página.

Primeira entidade com o domínio em português ([[ADR-0006 Domínio em português]]).

## Pendente

Decidido em 2026-12-22: **uma categoria por evento**, em `events.categoria_id`
(`V7__liga_evento_a_categoria.sql`). A migração fez os passos 1 e 2 (coluna nula + preenchimento
a partir do texto antigo: "Show" → `shows`, "Comédia" → `stand-up`...). Falta o passo 3:
`NOT NULL` e parar de gravar `events.category`, quando a vitrine passar a ler a categoria
pela chave.
