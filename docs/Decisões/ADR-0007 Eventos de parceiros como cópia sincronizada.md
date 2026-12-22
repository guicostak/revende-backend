---
tags: [adr, catalogo, integracao]
status: proposta
data: 2026-12-22
---

# ADR-0007 — Eventos de parceiros como cópia sincronizada

**Status:** Proposta · **Data:** 2026-12-22

## Contexto

A Revende vai se integrar a **parceiros**: plataformas de ingresso e produtoras que emitem
o ingresso original. De cada parceiro esperamos duas APIs: uma que lista os eventos dele e
outra que confirma se um ingresso ainda é válido.

Surgiu a pergunta: vale guardar os eventos no nosso banco? Com 1000 parceiros, a tabela
`events` cresceria sem parar. A alternativa seria guardar só a referência
(`parceiro` + id do evento lá) e buscar o resto na API do parceiro a cada vez.

Os fatos que pesam:

- **A vitrine é uma consulta.** "Shows em São Paulo neste fim de semana" filtra por cidade,
  categoria e data, ordena e pagina — [[ADR-0004 Vitrine como modelo de leitura]]. Sem os
  eventos aqui, cada busca chamaria todos os parceiros e juntaria o resultado em memória:
  ficaria tão lenta quanto o parceiro mais lento, e cairia junto com qualquer um deles.
- **As páginas que precisam ranquear** (`/` e `/evento/{id}` no front) são renderizadas no
  servidor, e o `sitemap.xml` lista todos os eventos. Depender de uma API de terceiro a cada
  visita deixa a página lenta ou fora do ar — e o buscador penaliza os dois.
- **Numa disputa, vale o que o comprador viu.** Se o parceiro mudar nome, data ou local, a
  nossa cópia é o registro do que estava anunciado.
- **Nem todo evento terá parceiro.** Hoje quem cadastra o evento é quem vende, e boa parte
  dos ingressos revendidos vem de plataformas que nunca vão se integrar conosco.
- **O volume é pequeno para o Postgres.** 1000 parceiros com 500 eventos ativos cada são
  500 mil linhas, algumas centenas de MB. Evento passado pode ser arquivado ou particionado
  por data.

O que de fato escala mal com 1000 parceiros são as **integrações**: cada um com formato,
autenticação e limite de chamadas diferentes.

## Decisão

**Guardamos os eventos dos parceiros como uma cópia sincronizada; a validade do ingresso
consultamos sempre na hora.**

1. Nova tabela `parceiros`: quem emite o ingresso e como falamos com ele (nome, slug, tipo
   de integração, se está ativo).
2. `events` ganha a origem: `parceiro_id` (nulo para evento criado na Revende),
   `evento_externo_id` — o par é único — e `sincronizado_em`.
3. **O parceiro é a fonte da verdade do evento.** Nossa cópia é atualizada por aviso do
   parceiro (webhook) ou por busca periódica. Evento cancelado lá sai da vitrine aqui.
4. **A validade do ingresso nunca é guardada.** Consultamos a API do parceiro ao publicar o
   anúncio e de novo no checkout. É esse fato que sustenta a proteção do pagamento.
5. Cada parceiro é um **adaptador** atrás de uma porta comum de saída (buscar eventos,
   validar ingresso), em `catalog/adapter/out`. Parceiro novo é adaptador novo; o domínio
   não muda — [[ADR-0001 Adotar arquitetura hexagonal]].

Nomes em português, como manda [[ADR-0006 Domínio em português]]. `events` mantém o nome
atual até o agregado ser remodelado.

## Consequências

**Positivas:**

- A vitrine continua sendo uma consulta SQL, rápida e indexada, independente dos parceiros.
- Parceiro fora do ar não derruba a vitrine nem as páginas que ranqueiam.
- Evento com e sem parceiro convivem no mesmo modelo.
- O ponto de escala — integrar parceiro novo — fica isolado em adaptadores.

**Negativas:**

- A cópia pode ficar desatualizada entre uma sincronização e outra.
- Cada parceiro exige um trabalho de sincronização (agendamento, retentativa, conflitos).
- Um mesmo show pode existir duas vezes: criado por quem vende e importado de um parceiro.

**Mitigação:**

- `sincronizado_em` mostra a idade da cópia; antes de cobrar, a validação do ingresso é
  feita na hora, então cópia velha nunca vende ingresso inválido.
- Webhook quando o parceiro oferece; busca periódica como rede de segurança.
- Duplicatas: ao importar, procurar evento manual com mesmo local e horário e oferecer a
  fusão — regra a escrever quando o primeiro parceiro entrar.

## Alternativas descartadas

- **Guardar só `parceiro_id` + `evento_externo_id` e buscar o resto na API do parceiro** —
  busca, filtro, SEO e disponibilidade passariam a depender do parceiro mais lento; não
  atende evento sem parceiro; e não registra o que o comprador viu.
- **Guardar também a validade do ingresso** — o ingresso pode ser transferido ou cancelado
  no parceiro a qualquer momento; uma validade guardada vira promessa falsa no checkout.

## Em aberto

- Os parceiros são empresas com quem a Revende fecha acordo, ou a ideia é validar ingressos
  de qualquer plataforma, mesmo sem acordo? A resposta muda o desenho da validação — ver
  [[Perguntas em Aberto]].

Ver [[Índice de Decisões]]
