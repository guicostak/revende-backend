---
tags: [caso-de-uso, identity]
endpoint: POST /api/auth/login · POST /api/auth/refresh · POST /api/auth/logout
auth: público
---

# UC-02 — Autenticar

**Ator:** usuário cadastrado · **Objetivo:** abrir, manter e encerrar a sessão.

## Entrar — `POST /api/auth/login`

1. Envia `email`, `password` e, opcional, `rememberMe` ("manter conectado"; ausente = desmarcado).
2. Se esse e-mail, vindo desse IP, errou a senha 5 vezes nos últimos 15 minutos: **429**,
   com `Retry-After`, mesmo com a senha certa.
3. Confere a senha contra o hash BCrypt — e contra um hash descartável quando o e-mail não
   existe, para os dois casos levarem o mesmo tempo.
4. Responde **200** com `token` (1 h), `refreshToken`, `userId`, `name`, `email`.

| `rememberMe` | Refresh token vale | No navegador |
|---|---|---|
| `true` | 30 dias desde o último uso | sobrevive a fechar o navegador |
| `false` / ausente | 1 dia desde o último uso | o front descarta ao fechar o navegador |

O cadastro abre a sessão desmarcada. A renovação herda a escolha do login (coluna
`persistent` em `refresh_tokens`).

## Renovar — `POST /api/auth/refresh`

Troca o refresh token por um par novo e revoga o velho. Token já trocado sendo usado de
novo é sinal de roubo: revoga todas as sessões da conta.

## Sair — `POST /api/auth/logout`

Revoga o refresh token desta sessão — sair no celular não derruba o computador. Sempre
**204**, também para token desconhecido ou já revogado. O access token emitido antes
continua valendo até vencer (no máximo 1 h): não é revogável, por isso é curto.

## Erros

| Situação | Resposta |
|---|---|
| Senha errada, e-mail sem conta ou conta bloqueada | **401**, a mesma mensagem nos três — não revela se o e-mail tem conta |
| 5 senhas erradas do mesmo e-mail e IP em 15 min | **429** com `Retry-After` |
| Campo em branco | **400** com `fields` |

## Limite de tentativas

Por **e-mail + IP**, não só por e-mail: só por e-mail, qualquer um trancaria a conta de outra
pessoa errando a senha dela de propósito. A contagem é em memória (`InMemoryLoginAttempts`),
o que basta com uma instância só; com mais de uma, vai para banco ou Redis. O IP vem do
`X-Forwarded-For` lido pelo Tomcat (`server.forward-headers-strategy: native`).

## Senha e os 72 bytes

O BCrypt só lê os primeiros 72 **bytes**. Cadastro e redefinição recusam senha acima disso
(`@MaxUtf8Bytes`), não só acima de 72 caracteres: letra acentuada ocupa 2 bytes, emoji 4.

## Código

`AuthController` → `LoginService`, `RefreshSessionService`, `LogoutService`, `SessionIssuer`.

## Testes

`LoginServiceTest`, `InMemoryLoginAttemptsTest`, `SessionEndToEndTest`.
