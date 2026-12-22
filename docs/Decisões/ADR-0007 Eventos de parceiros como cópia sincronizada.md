---
tags: [adr, catalogo, integracao]
status: proposta
data: 2026-12-22
---

# ADR-0007 — Eventos de parceiros como cópia sincronizada

**Status:** Proposta · **Data:** 2026-12-22 · **Revista:** 2026-12-22 (parceiro obrigatório)

> [!important] Revisão
> O parceiro passou a ser **obrigatório**: todo evento tem um, e sem ele não há anúncio. E
> parceiro é **toda plataforma que vende ingresso**, com ou sem acordo — o que varia é o
> modo de transferência. Os itens 1, 2 e 4 abaixo já estão ajustados; o detalhe está em
> [[Parceiros e transferência do ingresso]].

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
- **Todo evento tem parceiro, mas nem todo parceiro terá integração.** O art. 17 do decreto
  exige a transferência pela plataforma oficial, então a Revende precisa saber qual é. Mas
  boa parte dos ingressos revendidos vem de plataformas que nunca vão se integrar conosco.
- **O volume é pequeno para o Postgres.** 1000 parceiros com 500 eventos ativos cada são
  500 mil linhas, algumas centenas de MB. Evento passado pode ser arquivado ou particionado
  por data.

O que de fato escala mal com 1000 parceiros são as **integrações**: cada um com formato,
autenticação e limite de chamadas diferentes.

## Decisão

**Guardamos os eventos dos parceiros como uma cópia sincronizada; a validade do ingresso
consultamos sempre na hora.**

1. Nova tabela `parceiros`: quem emite o ingresso e como a troca de titular acontece nele
   (nome, slug, `modo_de_transferencia` — `NA_PLATAFORMA`, `API` ou `NAO_PERMITE` —, prazo
   para transferir, dados exigidos do novo titular, se está ativo).
2. `events` ganha `parceiro_id`, **obrigatório**: sem parceiro, o evento não aceita anúncio.
   Evento criado na Revende também aponta para a plataforma que emitiu o ingresso. Quando
   houver sincronização, entram `evento_externo_id` — o par com `parceiro_id` é único — e
   `sincronizado_em`.
3. **O parceiro é a fonte da verdade do evento.** Nossa cópia é atualizada por aviso do
   parceiro (webhook) ou por busca periódica. Evento cancelado lá sai da vitrine aqui.
4. **A validade do ingresso nunca é guardada.** Nos parceiros com API, consultamos ao
   publicar o anúncio e de novo no checkout. Nos parceiros sem API (`NA_PLATAFORMA`), quem
   vende transfere na plataforma e o comprador confirma; a proteção vem da conta de garantia.
5. Cada parceiro é um **adaptador** atrás de uma porta comum de saída (buscar eventos,
   validar ingresso), em `catalog/adapter/out`. Parceiro novo é adaptador novo; o domínio
   não muda — [[ADR-0001 Adotar arquitetura hexagonal]].

Nomes em português, como manda [[ADR-0006 Domínio em português]]. `events` mantém o nome
atual até o agregado ser remodelado.

## Consequências

**Positivas:**

- A vitrine continua sendo uma consulta SQL, rápida e indexada, independente dos parceiros.
- Parceiro fora do ar não derruba a vitrine nem as páginas que ranqueiam.
- Parceiro com e sem integração convivem no mesmo modelo: integrar é trocar o modo, não remodelar.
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

- ~~Os parceiros são empresas com quem a Revende fecha acordo, ou a ideia é validar ingressos
  de qualquer plataforma, mesmo sem acordo?~~ **Respondida em 2026-12-22:** toda plataforma
  que vende ingresso é parceiro; o acordo só muda o modo de transferência.
- Homologação de um parceiro com API, lista inicial e plataforma fora da lista — ver
  [[Parceiros e transferência do ingresso]].

Ver [[Índice de Decisões]]
