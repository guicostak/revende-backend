---
tags: [caso-de-uso, identity]
endpoint: POST /api/auth/reset-password
auth: público (o token do link é a credencial)
---

# UC-13 — Redefinir senha

**Ator:** quem abriu o link do e-mail · **Objetivo:** trocar a senha e voltar a entrar.

## Pré-condições

Ter um link de [[UC-12 Pedir redefinição de senha]] ainda válido e não usado.

## Fluxo principal

1. Envia `token` e `password` (6 a 72 caracteres, a mesma régua do cadastro).
2. Sistema confere o token: existe, não venceu, não foi usado, conta ativa.
3. Marca o token como usado de forma **atômica** — dois envios simultâneos, uma troca só.
4. Grava o hash BCrypt da senha nova.
5. **Revoga todos os refresh tokens** da conta e invalida os outros links pendentes.
6. Responde **204**. A pessoa entra de novo com a senha nova.

## Regras

[[RN-015 Recuperação de senha por link de uso único]] · [[RN-002 Senha mínima e hash BCrypt]]

## Erros

| Situação | Resposta |
|---|---|
| Senha fora da régua | **400** com o campo `password` |
| Token inexistente, vencido, já usado, conta bloqueada | **400** "Este link de redefinição é inválido ou expirou. Peça um novo." |

## Código

`AuthController.resetPassword` → `ResetPasswordService`.

## Testes

`ResetPasswordServiceTest` · `AuthControllerTest` · `PasswordResetEndToEndTest`
