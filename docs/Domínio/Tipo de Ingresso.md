---
tags: [dominio, catalog, marketplace]
contexto: Catalog
codigo: src/main/java/com/revende/backend/catalog/entity/TipoDeIngresso.java
---

# Tipo de Ingresso

`TipoDeIngresso` — um dos ingressos que um [[Evento]] vende: "Pista", "Pista Premium",
"Camarote", "Plateia", "Meia-entrada". **Cada evento tem a sua lista** (tabela
`tipos_de_ingresso`, V13), e o [[Anúncio de Ingresso]] aponta para um item dela.

## Por que uma lista por evento, e não um enum

Até 2026-12-23 era o enum `TicketType` (`INTEIRA`, `MEIA`, `VIP`, `BACKSTAGE`). Não descrevia
nenhum evento de verdade: show vende pista e camarote, teatro vende plateia e balcão, jogo vende
arquibancada e cadeira. Quem anunciava escolhia o que menos errava, e quem comprava não sabia
qual setor estava levando.

O nome vem do vocabulário das plataformas: Sympla, Ingresso.com e Eventim chamam isso de **tipo
de ingresso** na página do evento e no checkout ([[ADR-0006 Domínio em português]]).

## Atributos

| Campo | Tipo | Nota |
|---|---|---|
| `id` | Long | |
| `eventId` | Long | o evento que vende; some junto com ele (`ON DELETE CASCADE`) |
| `nome` | String(80) | único dentro do evento — quem anuncia não saberia entre dois "Pista" |
| `meiaEntrada` | boolean | quem usa precisa comprovar o direito na porta (Lei 12.933/2013) |
| `ordem` | int | a ordem da lista, a mesma da plataforma; empate vai por nome |

## Regras

- **O tipo do anúncio é do mesmo evento.** O caso de uso confere (400 em `tipoDeIngressoId`) e
  o banco garante com a FK composta `(tipo_de_ingresso_id, event_id)`: nem um script consegue
  gravar o anúncio do show A com o camarote do show B.
- **Evento sem lista nasce com Inteira e Meia-entrada** — o mínimo que a lei garante em evento
  cultural e esportivo. Quem cadastra pode mandar a lista (`tiposDeIngresso`, até 20).
- **Tipo usado por anúncio não sai** (`ON DELETE RESTRICT`): o anúncio perderia o que vende.
- Meia-entrada é marcada pelo campo, não pelo nome: "Estudante" pode ser meia sem ter "meia"
  no nome. O `/anunciar` avisa quem vende quando o tipo é meia.

## Endpoint

`GET /api/events/{id}/tipos-de-ingresso` — público, na ordem do evento; 404 se o evento não
existe. O anúncio traz `tipoDeIngresso: { id, nome, meiaEntrada }`.

## Pontos em aberto

- O tipo é **declarado por quem vende**, sem conferência contra o ingresso real.
- Revender meia para quem não tem direito: hoje só há aviso a quem vende. Ver
  [[Perguntas em Aberto]].
- Sem relação entre tipo e faixa de preço esperada.
- A lista dos eventos de parceiro vai vir da plataforma quando a sincronização existir
  ([[ADR-0007 Eventos de parceiros como cópia sincronizada]]).

Usado por [[Anúncio de Ingresso]] no [[Contexto Marketplace]]; mora no [[Contexto Catalog]].
