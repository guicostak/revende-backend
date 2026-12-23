---
tags: [caso-de-uso, catalog]
endpoint: GET /api/events
auth: público
---

# UC-03 — Listar eventos

**Ator:** qualquer pessoa, sem login · **Objetivo:** descobrir shows disponíveis.

## Fluxo principal

1. Opcionalmente informa `?city=` ou `?name=`.
2. Sistema aplica **um** filtro (cidade tem precedência) ou devolve tudo.
3. Responde **200** com a lista de [[Evento]].

## Regras

[[RN-013 Busca de eventos por cidade ou nome]] · [[RN-016 Eventos mais relevantes primeiro]]

## Fluxos alternativos

- Sem parâmetro → catálogo inteiro, sem limite (**problema de escala**).
- `city` + `name` → `name` é ignorado silenciosamente.
- Nenhum resultado → `200` com lista vazia (correto, não é 404).

## Dívidas

Sem paginação, sem ordenação definida (a ordem vem do banco, não é garantida),
sem filtro por data — evento que já passou aparece normalmente.

## Código

`EventController.list` → `EventService.list` → `EventRepository`.

## Testes

filtro por cidade case-insensitive · filtro por trecho do nome · sem filtro devolve tudo ·
ordem estável e explícita quando a paginação entrar.

## Na v2 (2026-12-21)

Implementado. Os furos da v1 saíram:
- **paginado** (`page`, `size` até 60) com ordem explícita: data do evento, depois id;
- `city` e `name` **se somam** — nenhum filtro é ignorado em silêncio;
- só **evento futuro** aparece; o passado continua acessível por [[UC-04 Detalhar evento]].

## Na v3 (2026-12-23)

`?name=` virou `?q=`: cada palavra procurada no nome, no local e na cidade, em qualquer ordem,
sem acento nem caixa, com índice de trigramas. É a busca do campo de evento do `/anunciar`.
Detalhe em [[RN-013 Busca de eventos por cidade ou nome]].

`?ordem=relevancia` (mesmo dia): primeiro os eventos com mais gente vendendo, com peso para
o que acontece logo. São as sugestões do campo de evento antes de a pessoa digitar, e a ordem
da busca dele. Detalhe em [[RN-016 Eventos mais relevantes primeiro]].
