---
tags: [caso-de-uso, identity]
endpoint: POST /api/auth/confirm-email · POST /api/me/email-confirmation
auth: público (token do link) · JWT (reenviar)
---

# UC-14 — Confirmar e-mail

**Ator:** quem criou a conta · **Objetivo:** provar que o e-mail é seu, para poder anunciar
e comprar.

A conta entra e navega na hora, sem confirmar. A confirmação só é exigida para anunciar e
comprar (decisão de 2026-12-22): pedir antes faz mais gente desistir do cadastro no meio.

## Fluxo principal

1. No cadastro ([[UC-01 Registrar conta]]), o sistema gera um token de 256 bits, guarda
   **só o SHA-256** em `users`, com validade de 48 horas, e envia o link por e-mail
   (assíncrono).
2. A pessoa abre o link (`/confirmar-email?token=...` no front), que chama
   `POST /api/auth/confirm-email` com `token`.
3. O sistema marca `email_verified` e `email_verified_at`, apaga o token e responde **204**.

**Reenviar:** `POST /api/me/email-confirmation`, com sessão. Gera um link novo, que
substitui o anterior. Conta já confirmada não recebe nada, e a resposta é a mesma (204).

## Regras

- Só o último link vale; usado, ele morre.
- Um minuto entre dois envios para a mesma conta, para o botão não virar forma de lotar a
  caixa de entrada de alguém.
- Confirmar não exige sessão: o link pode ser aberto no celular, sem estar logado.

## Erros

| Situação | Resposta |
|---|---|
| Token inválido, vencido, já usado, ou conta bloqueada | **400** "Este link de confirmação é inválido ou expirou. Peça um novo em Minha conta." |
| Reenviar em menos de 1 minuto | **429** com `Retry-After` |
| Reenviar sem sessão | **401** |

## Código

`AuthController.confirmEmail` → `ConfirmEmailService`. `MeController.requestEmailConfirmation`
→ `RequestEmailConfirmationService` → `EmailConfirmationIssuer` →
`EmailConfirmationNotifierPort` (`EmailConfirmationMailNotifier`).

## Testes

`EmailConfirmationServicesTest` (unidade) e `EmailConfirmationEndToEndTest` (cadastro,
link, uso único, reenvio, intervalo, sessão).

## Falta

- Exigir o e-mail confirmado em `POST /api/listings` (e na compra, quando existir).
- A tela `/confirmar-email` no front.
