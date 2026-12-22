---
tags: [regra-de-negocio, identity, seguranca, parcial]
contexto: Identity
codigo: src/main/java/com/revende/backend/identity/adapter/security/JwtTokenIssuer.java
---

# RN-003 — Sessão stateless por JWT

> Quem entra recebe um **access token** de 1 hora, enviado em `Authorization: Bearer
> <token>`, e um **refresh token** de 7 dias que troca a sessão por uma nova. O servidor
> não guarda sessão para o access token; o refresh token mora no banco e pode ser revogado.

## Por quê

API consumida por um front separado e escalável na horizontal, sem store de sessão
compartilhado. Access token curto limita o estrago de um vazamento; o refresh dá sessão
longa sem obrigar a pessoa a entrar de novo a cada hora.
Ver [[ADR-0005 Sessão com access token curto e refresh token rotativo]], que substituiu
[[ADR-0002 JWT stateless sem refresh token]].

## Implementação

- `JwtTokenIssuer` assina com HMAC-SHA, `subject` = **id do usuário**, claim `email`,
  validade `revende.jwt.expiration-ms` (1 h).
- `JwtAuthenticationFilter` lê o `subject`, confere que a conta está ativa e popula o
  `SecurityContext`. Sessão `STATELESS` no `SecurityConfig`.
- `RefreshSessionService` (`POST /api/auth/refresh`): o refresh é guardado só como hash
  SHA-256, **rotaciona a cada uso**, e apresentar um já usado revoga **todas** as sessões
  da conta. Conta inativa não renova.
- Redefinir a senha revoga todas as sessões ([[RN-015 Recuperação de senha por link de uso único]]).

## Furos

1. **Sem logout no servidor.** Sair apaga os tokens no navegador; o refresh continua
   válido no banco até vencer. Falta `POST /api/auth/logout`.
2. **Segredo de desenvolvimento não é barrado.** `REVENDE_JWT_SECRET` tem default em
   `application.yml`; nada impede o boot fora do perfil local com ele.
3. **Token inválido não deixa rastro.** O filtro trata assinatura ruim e token expirado
   como "sem autenticação" — o comportamento certo — mas sem log.
4. **O token não carrega papel** — ver [[RN-010 Quem pode cadastrar evento]].

## Testes esperados

Já existem: renovação com rotação, refresh desconhecido, vencido, já usado, e duas
renovações simultâneas com o mesmo token (só uma vence); reuso derruba a sessão inteira.

Faltam:

- access token expirado ou com assinatura adulterada → 401 numa rota protegida
- logout revoga o refresh (quando existir)

Aplicada em [[UC-02 Autenticar]] e em toda rota protegida.
