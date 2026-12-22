---
tags: [adr, seguranca, identity]
status: aceita
data: 2026-09-02
---

# ADR-0005 — Sessão com access token curto e refresh token rotativo

**Status:** Aceita · **Data:** 2026-09-02 (registrada em 2026-12-22) · Substitui
[[ADR-0002 JWT stateless sem refresh token]]

## Contexto

A [[ADR-0002 JWT stateless sem refresh token]] aceitou um JWT de 24 h sem revogação com a
ressalva de que a plataforma não movimentaria dinheiro. Essa condição caiu: o produto vai
reter o pagamento até a entrega do ingresso ([[RN-016 Pagamento retido até a entrega]]).
Com dinheiro em jogo, um token vazado que vale um dia inteiro e não pode ser invalidado —
nem na troca de senha — deixou de ser aceitável.

A decisão foi implementada em 2026-09-02 (`2142441`, depois `cbb57f4` e `c71a58f`); esta
nota a registra depois do fato.

## Decisão

Adotamos dois tokens:

- **Access token**: JWT assinado (HMAC-SHA), **1 hora**, `subject` = id do usuário, com o
  e-mail como claim. Continua sem estado no servidor — e por isso é curto: a janela de
  estrago de um vazamento é exatamente a validade dele.
- **Refresh token**: valor aleatório de `SecureRandom`, **7 dias**, guardado no banco só
  como hash SHA-256 (`refresh_tokens.token_hash`). **Rotaciona a cada uso**: `POST
  /api/auth/refresh` revoga o usado e emite um par novo.
- **Reuso é tratado como roubo**: apresentar um refresh já revogado revoga **todas** as
  sessões da conta. A revogação é atômica (`revokeIfActive`) para duas requisições
  simultâneas com o mesmo token não ganharem as duas.
- Redefinir a senha encerra todas as sessões ([[RN-015 Recuperação de senha por link de uso único]]).

Validades em `revende.jwt.expiration-ms` e `revende.jwt.refresh-expiration-ms`, por
variável de ambiente.

## Consequências

**Positivas:** sessão longa para quem usa (7 dias sem novo login) com access token curto;
revogação real por conta; roubo de refresh detectável.

**Negativas:** uma tabela e uma ida ao banco a cada renovação; o access token emitido
continua valendo até expirar mesmo depois da revogação (até 1 h).

**Mitigação:** a validade curta do access token é o teto do estrago. O frontend renova de
forma transparente ao receber 401 (`httpClient`), então encurtar mais é possível sem
mudar a experiência.

## O que ainda falta

- **Não há logout no servidor**: sair só apaga os tokens do navegador. Falta
  `POST /api/auth/logout` revogando o refresh apresentado.
- **O segredo de desenvolvimento não é barrado no boot**: `REVENDE_JWT_SECRET` tem default
  em `application.yml`, e nada impede que ele valha fora do perfil local.
- **Token inválido não é registrado**: `JwtAuthenticationFilter` trata assinatura ruim e
  token expirado como "sem autenticação" (o certo) sem deixar rastro em log.

## Alternativas descartadas

- **Manter a ADR-0002 com validade menor** — sem refresh, encurtar o token só obriga a
  pessoa a entrar de novo toda hora.
- **Sessão em servidor** — exigiria store compartilhado; o refresh no banco dá revogação
  sem tornar cada requisição dependente de sessão.
- **Refresh em cookie `HttpOnly`** — protege melhor contra XSS, mas o frontend hoje guarda
  os tokens em `localStorage`. Fica como evolução, com decisão própria.

Ver [[RN-003 Sessão stateless por JWT]] · [[Índice de Decisões]]
