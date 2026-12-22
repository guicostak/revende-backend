---
tags: [moc, adr]
---

# Índice de Decisões (ADR)

Decisão estrutural registrada é decisão que não precisa ser rediscutida a cada sprint.
Uma ADR **nunca é editada depois de aceita** — é substituída por outra que a supera.

| # | Decisão | Status | Data |
|---|---|---|---|
| 0001 | [[ADR-0001 Adotar arquitetura hexagonal]] | Aceita | 2026-08-27 |
| 0002 | [[ADR-0002 JWT stateless sem refresh token]] | Substituída pela 0005 | 2026-08-27 |
| 0003 | [[ADR-0003 Cancelamento lógico de anúncio]] | Aceita | 2026-08-27 |
| 0004 | [[ADR-0004 Vitrine como modelo de leitura]] | Aceita | 2026-12-21 |
| 0005 | [[ADR-0005 Sessão com access token curto e refresh token rotativo]] | Aceita | 2026-09-02 |

## Decisões que faltam

Cada uma bloqueia trabalho real — ver [[Perguntas em Aberto]]:

- Quem pode cadastrar evento ([[RN-010 Quem pode cadastrar evento]])
- Como a retenção do pagamento entra no código (gateway atrás de uma porta, pedido como agregado) — a direção está em [[RN-016 Pagamento retido até a entrega]]; falta a ADR antes da primeira linha
- Teto ou sinalização de ágio ([[RN-004 Preço de revenda é livre]])

Nova decisão → [[Template - ADR]]. Voltar: [[Home]]
