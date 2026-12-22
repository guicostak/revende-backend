---
tags: [caso-de-uso, catalog, atencao]
endpoint: POST /api/events
auth: JWT
---

# UC-05 — Cadastrar evento

**Ator:** qualquer usuário autenticado · **Objetivo:** colocar um show no catálogo para
poder anunciar ingressos dele.

## Fluxo principal

1. Envia `name`, `date`, `venue`, `city`, `categoria`, `parceiro` (obrigatórios) +
   `description`, `imageUrl`. `categoria` é o slug de uma [[Categoria]]; fora da lista, 400
   com `fields.categoria`. `parceiro` é o slug da plataforma que emitiu o ingresso; fora da
   lista de `GET /api/parceiros` (suspensa ou que não permite troca), 400 com
   `fields.parceiro` — ver [[Parceiros e transferência do ingresso]].
   `city` é o nome oficial do município, padronizado no front pela lista do IBGE.
2. Sistema valida e grava.
3. Responde **201** com o evento criado.

## Regras

[[RN-010 Quem pode cadastrar evento]] ⚠️

## ⚠️ Lacuna de autorização

Não há papel: **qualquer conta criada agora cadastra evento**. O controller nem recebe
`Authentication`, então **a autoria não é registrada**. Sem chave natural, duplicatas passam.

Enquanto [[RN-010 Quem pode cadastrar evento]] não for decidida, trate este endpoint como
provisório e não construa nada que dependa de catálogo confiável.

## Erros

| Situação | Hoje |
|---|---|
| Campo obrigatório faltando | 400 com mapa `fields` ✅ |
| Plataforma fora da lista | 400 com `fields.parceiro` ✅ |
| Sem token | 401 ✅ |
| Data no passado | **aceito** — não há validação |
| Evento duplicado | **aceito** — não há chave natural |

## Código

`EventController.create` → `EventService.create`.

## Testes

sem token → 401 · payload mínimo válido → 201 · campo obrigatório ausente → 400 ·
(quando a regra existir) usuário sem papel → 403.

## Na v2 (2026-12-21)

Implementado com o mínimo enquanto [[RN-010 Quem pode cadastrar evento]] não é decidida:
qualquer conta cadastra, mas a **autoria fica gravada** (`created_by`). A data precisa ser
**futura** (400). Imagem só por link `https`. Duplicata continua passando.
