---
tags: [dominio, agregado, catalog]
contexto: Catalog
codigo: src/main/java/com/revende/backend/model/Event.java
---

# Evento

Show, festival ou jogo com data e local. Contexto: [[Contexto Catalog]].

## Atributos

| Campo | Tipo | Obrigatório | Nota |
|---|---|---|---|
| `id` | Long | gerado | |
| `name` | String | sim | usado na busca por nome (contains, case-insensitive) |
| `description` | String(2000) | não | |
| `date` | LocalDateTime | sim | **sem fuso** — ver [[Perguntas em Aberto]] |
| `venue` | String | sim | casa de show / estádio |
| `city` | String | sim | texto, sem tabela própria (decisão de 2026-12-22): o front só envia nome de município do IBGE, na grafia oficial. Usada na busca por cidade (igualdade, case-insensitive) |
| `categoriaId` | Long → [[Categoria]] | sim na API, nula no banco | **uma categoria por evento**. A API recebe o slug (`categoria`); slug fora da lista é 400 no campo |
| `category` | String | não | legado: recebe o nome da categoria enquanto a vitrine e a resposta leem dele. Sai no passo 3 da migração |
| `imageUrl` | String | não | URL externa, sem upload |

## Invariantes que faltam

- Nada impede `date` no passado.
- Não há chave natural: dois eventos idênticos podem coexistir.
- `categoria_id` ainda aceita nulo no banco: eventos antigos cujo texto não casou com
  nenhuma categoria (V7). O `NOT NULL` é o passo 3, quando não restar nenhum.

## Relações

- Um evento tem N [[Anúncio de Ingresso]] — ver [[RN-011 Anúncio exige evento existente]].
- Apagar evento com anúncios não é tratado (não há endpoint de exclusão).

## Regras

[[RN-010 Quem pode cadastrar evento]] · [[RN-013 Busca de eventos por cidade ou nome]]
