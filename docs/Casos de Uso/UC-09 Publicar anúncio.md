---
tags: [caso-de-uso, marketplace, critico]
endpoint: POST /api/listings
auth: JWT
---

# UC-09 — Publicar anúncio

**Ator:** vendedor autenticado · **Objetivo:** colocar ingressos à venda.
É o caso de uso central do produto.

## Pré-condições

Usuário autenticado ([[RN-003 Sessão stateless por JWT]]) e [[Evento]] já cadastrado
([[RN-011 Anúncio exige evento existente]]).

## Fluxo principal

1. Envia `eventId`, `tipoDeIngressoId`, `originalPrice`, `price`, `quantity`, `description`.
2. Sistema resolve o vendedor pelo token e carrega o evento. O evento precisa ter parceiro
   que aceite revenda, e o organizador não pode ter proibido a troca de titular — sem isso
   a garantia não tem como conferir a entrega ([[Parceiros e transferência do ingresso]]).
3. Cria o [[Anúncio de Ingresso]] com status `ATIVO`.
4. Responde **201** com o anúncio, evento embutido e dados públicos do vendedor.

## Regras aplicadas

[[RN-004 Preço de revenda é livre]] · [[RN-005 Anúncio nasce ativo]] ·
[[RN-009 Lote de ingressos é indivisível]] · [[RN-011 Anúncio exige evento existente]]

## Erros

| Situação | Hoje | Deveria ser |
|---|---|---|
| Sem token | 401 ✅ | |
| `eventId` inexistente | 404 ✅ | |
| Evento sem parceiro que aceite revenda | 409 ✅ | |
| Preço ou quantidade ≤ 0 | 400 ✅ | |
| Tipo de ingresso de outro evento | 400 em `tipoDeIngressoId` ✅ | |
| Evento já ocorrido | **aceito** | recusar (regra a decidir) |

## Alvo hexagonal

```
PublishListingUseCase (port in)
  ← ListingController
  → LoadEventPort, SaveListingPort, LoadSellerPort (ports out)
  → TicketListing.publish(...)   // invariantes no domínio
```

Sem `@Transactional` hoje: criar e salvar rodam fora de transação explícita.
Ver [[CLAUDE]] §2.3 e [[Dívidas Técnicas]].

## Testes

publicação válida → 201 e status `ATIVO` · evento inexistente → 404 · preço negativo → 400 ·
sem token → 401 · o vendedor gravado é **o do token**, nunca um id vindo do corpo.

## Na v2 (2026-12-21)

Implementado. Vendedor vem **só do token**. Evento inexistente → **404**; evento que já
começou → **409**. `ticketType` inválido → **400** listando os valores aceitos. Quantidade
de 1 a 20. Transação explícita no caso de uso.

## Na v3 (2026-12-23)

`ticketType` saiu: o corpo leva `tipoDeIngressoId`, um dos tipos que o evento vende
(`GET /api/events/{id}/tipos-de-ingresso`). Tipo de outro evento ou inexistente → **400** no
campo `tipoDeIngressoId`. Ver [[Tipo de Ingresso]].
