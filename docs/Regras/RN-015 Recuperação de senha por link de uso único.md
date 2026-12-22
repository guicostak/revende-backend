---
tags: [regra-de-negocio, identity, seguranca, implementada]
contexto: Identity
codigo: src/main/java/com/revende/backend/identity/application/service/ResetPasswordService.java
---

# RN-015 — Recuperação de senha por link de uso único

> Quem esqueceu a senha recebe por e-mail um link que vale **30 minutos**, serve **uma vez**
> e, ao ser usado, encerra todas as sessões abertas da conta.

## Por quê

Sem recuperação, esquecer a senha é perder a conta — e com ela os anúncios publicados.
Ao mesmo tempo, o link é uma chave da conta: precisa durar pouco, servir uma vez e não
revelar quem tem cadastro.

## Implementação

- Pedido: `RequestPasswordResetService`. Token aleatório de 256 bits; o banco guarda só o
  SHA-256 (`password_reset_tokens.token_hash`).
- Troca: `ResetPasswordService`. `markUsedIfAvailable` é um `UPDATE ... WHERE used_at IS
  NULL` — a garantia de uso único está no banco, não num `if`.
- Envio: `SmtpPasswordResetNotifier`, `@Async`. O assíncrono existe para o tempo de
  resposta não denunciar se a conta existe.

## Invariantes

- A resposta do pedido é a mesma (204) exista a conta ou não.
- Token, link e e-mail nunca aparecem em log.
- Trocar a senha revoga todos os refresh tokens da conta.
- Um pedido novo invalida os links anteriores; no máximo um pedido por minuto por conta.

## Furos

- O **access token** já emitido continua valendo até expirar (1 h): JWT stateless não é
  revogável. Ver [[RN-003 Sessão stateless por JWT]].
- O intervalo de 1 minuto é por conta, não por IP: não impede alguém de varrer e-mails.
  Rate limit por IP fica para a borda (Cloud Armor / gateway).
- Falha de SMTP é só logada: a pessoa não fica sabendo que o e-mail não saiu.

## Testes esperados

- token válido troca a senha e derruba as sessões
- token vencido, usado ou desconhecido → 400 sem tocar na senha
- e-mail sem conta → 204 e nenhum envio

Aplicada em [[UC-12 Pedir redefinição de senha]] e [[UC-13 Redefinir senha]] · ver [[Índice de Regras]]
