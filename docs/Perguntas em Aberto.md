---
tags: [duvida, backlog]
---

# Perguntas em Aberto

> Estas mesmas questões estão no board FigJam do [[Business Model Canvas]].

Decisões de negócio que o código **não** responde e que ninguém registrou. Cada uma
vira uma [[Template - ADR|ADR]] quando for respondida. Enquanto estiverem aqui, qualquer
implementação que dependa delas precisa de confirmação antes.

## Preço e conformidade
- [ ] **Revenda acima do valor original é permitida em todo tipo de evento?** Hoje é livre
      ([[RN-004 Preço de revenda é livre]]). Existe legislação específica para eventos
      esportivos no Brasil — precisa de validação jurídica antes de virar produto.
- [ ] Existe teto de preço, ou alerta visual quando `price > originalPrice`?
- [ ] O `originalPrice` é declarado pelo vendedor sem prova. Vale exigir comprovante?

## Transação
- [x] **Como o comprador e o vendedor se encontram?** Pela plataforma: o comprador paga a
      Revende, que retém até a entrega — ver [[RN-016 Pagamento retido até a entrega]].
- [ ] Haverá entidade `Order`/`Purchase`? Isso muda o [[Status do Anúncio]] (entra `RESERVADO`).
- [x] Quem confirma que a venda ocorreu: o comprador, com liberação automática por prazo ([[RN-016 Pagamento retido até a entrega]]).
- [x] Modelo de receita: taxa percentual retida no split ([[RN-016 Pagamento retido até a entrega]]). Ainda não modelado no código.

## Confiança e fraude
- [ ] Como impedir venda do mesmo ingresso duas vezes? Não há vínculo com ingresso real.
- [ ] Verificação de identidade do vendedor (CPF, e-mail confirmado)? Hoje o cadastro é aberto.
- [ ] Avaliação de vendedor / reputação — citado no `README` como próximo passo, não modelado.

## Catálogo
- [ ] **Quem cria evento?** Hoje qualquer usuário logado — ver [[RN-010 Quem pode cadastrar evento]].
      Precisa de papel `ADMIN`, curadoria, ou integração com fonte oficial?
- [ ] Eventos duplicados: qual a chave natural (nome + data + local)?
- [ ] Evento que já passou some da vitrine? Não há regra hoje.

## Ciclo de vida
- [ ] Anúncio expira sozinho quando o evento acontece?
- [ ] Vendedor pode reativar um anúncio cancelado? Ver [[RN-007 Ciclo de vida do anúncio]].
- [ ] Vendedor pode editar preço de um anúncio ativo? Não há endpoint de edição.
