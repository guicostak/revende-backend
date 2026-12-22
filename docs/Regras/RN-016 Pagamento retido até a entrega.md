---
tags: [regra-de-negocio, marketplace, decidida]
contexto: Marketplace · Payments
codigo: ausente — contexto `payments` ainda não existe
---

# RN-016 — Pagamento retido até a entrega

> O comprador paga à plataforma, não ao vendedor. O dinheiro fica **retido** até o
> ingresso ser entregue, e só então é liberado para quem vendeu, já descontada a taxa da
> Revende. Ingresso não entregue, dinheiro devolvido.

Substitui [[RN-014 Plataforma não intermedia pagamento]].

## Por quê

Quem compra ingresso de um desconhecido chega esperando golpe — cambista, ingresso falso,
"PIX e sumiço". Sem a plataforma no meio do dinheiro, a Revende é só um classificado: não
tem como garantir entrega, não tem fato auditável para cobrar taxa e `VENDIDO` é uma
declaração do vendedor sem prova ([[UC-10 Marcar anúncio como vendido]]).

A retenção resolve as três coisas de uma vez: é o argumento de segurança do produto (o
único que o frontend pode usar — ver `revende-frontend/docs/negocio/protecao-do-pagamento.md`),
é de onde sai a receita, e transforma a venda num pedido com estados verificáveis.

## Decisões tomadas

Do plano técnico E2E (documento de planejamento, fora deste repositório):

| # | Decisão |
|---|---|
| D2 | Receita por **taxa percentual retida no split** (exemplo: 10%), parametrizável |
| D3 | Liberação pela **confirmação do comprador**, com **liberação automática por prazo** |
| D5 | Gateway de homologação: **Asaas sandbox** (Pix com split e Conta Escrow) |
| D7 | Rendimento sobre o saldo retido fica fora; a porta de pagamento é agnóstica de gateway |

Em aberto, com default proposto (vale o default se ninguém decidir até a fase indicada):

| # | Pergunta | Default |
|---|---|---|
| A1 | Quem paga a taxa da plataforma? | Vendedor, descontada no repasse |
| A2 | Quem paga a tarifa do Pix? | A Revende, dentro da taxa |
| A3 | Transferência do ingresso falha depois do pagamento? | Estorno integral; anúncio volta para revisão |
| A4 | Prazo para o comprador confirmar? | 7 dias após a transferência |

## Implementação

**Ausente.** Hoje não existe `Order`, `Payment` nem comprador como entidade; o código ainda
se comporta como descrevia a RN-014. Onde vai morar: um contexto `payments` com
`PaymentGatewayPort` e adapter do Asaas, e um pedido com estados próprios (pagamento
pendente, pago, ingresso transferido, liberado, estornado). Dinheiro sempre em
`BigDecimal`/`NUMERIC(19,2)`, split calculado em centavos pela Revende.

## Consequências para o resto do modelo

- Entra o **comprador** como papel ([[Glossário]]), e com ele dados de cobrança (CPF).
- O vendedor precisa de **dados de recebimento** (subconta no gateway) antes de o anúncio
  poder ser comprado. A lista exata de campos sai do spike do Asaas.
- [[Status do Anúncio]] ganha estado de reserva enquanto um pedido está em pagamento.
- Toda transição do pedido fica registrada por 2 anos (Decreto nº 13.108/2026, art. 15).

## Testes esperados

- pagamento confirmado → valor retido, vendedor ainda sem saldo
- comprador confirma o recebimento → valor liberado ao vendedor, taxa retida
- prazo vence sem confirmação → liberação automática
- ingresso não entregue → estorno integral ao comprador

Aplicada em: (futuros casos de uso de pedido) · ver [[Índice de Regras]]
