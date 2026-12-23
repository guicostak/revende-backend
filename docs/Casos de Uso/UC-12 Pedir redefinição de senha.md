---
tags: [caso-de-uso, identity]
endpoint: POST /api/auth/forgot-password
auth: público
---

# UC-12 — Pedir redefinição de senha

**Ator:** quem esqueceu a senha · **Objetivo:** receber um link para criar uma senha nova.

## Pré-condições

Nenhuma. A rota é pública e responde igual para qualquer e-mail.

## Fluxo principal

1. Envia `email`.
2. Se existe conta **ativa** com o e-mail e não houve pedido no último minuto: invalida
   links anteriores, gera um token de 256 bits, guarda **só o SHA-256** com validade de
   30 minutos e envia o link por e-mail (assíncrono).
3. Responde **204** — sempre.

## Regras

[[RN-015 Recuperação de senha por link de uso único]] · [[RN-001 E-mail único por conta]]

## Erros

| Situação | Resposta |
|---|---|
| E-mail malformado | **400** com o campo `email` |
| E-mail sem conta, conta bloqueada, pedido repetido em menos de 1 min | **204** (igual ao sucesso) |

## Código

`AuthController.forgotPassword` → `RequestPasswordResetService` → `PasswordResetTokenRepositoryPort`
e `PasswordResetNotifierPort` (`PasswordResetMailNotifier`, que envia pelo `EmailSender`: Resend ou SMTP).

## Testes

`RequestPasswordResetServiceTest` · `AuthControllerTest` · `PasswordResetEndToEndTest`
