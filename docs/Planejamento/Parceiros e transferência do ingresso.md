---
tags: [planejamento, dominio, catalog, parceiro, transferencia]
status: proposta
data: 2026-12-22
---

# Parceiros e transferência do ingresso — plano de modelagem

**Parceiro** é a plataforma que emitiu o ingresso original: Sympla, Eventim, Ingresso.com,
Ticketmaster... Todo evento tem um, e **sem parceiro não há anúncio**: é por ele que se sabe
onde o ingresso troca de titular e, quando houver integração, onde revalidá-lo.

A decisão de fundo está em [[ADR-0007 Eventos de parceiros como cópia sincronizada]],
revista com esta nota.

**O que já existe:**
- a tabela `parceiros` com a lista de esboço, `events.parceiro_id` e
  `events.transferencia_permitida` (migração `V11__cria_parceiros`);
- `GET /api/parceiros`, só com os que aceitam revenda;
- a criação de evento exige o parceiro (400 com `fields.parceiro` fora da lista), e o
  evento devolve `parceiro` e `aceitaAnuncio`;
- o anúncio é recusado (409) em evento sem parceiro que aceite revenda ou com a troca
  proibida pelo organizador;
- o `/anunciar` do front pede a plataforma ao criar evento e avisa, antes do envio, quando
  o evento escolhido não aceita anúncio.

**O que falta:** o `NOT NULL` em `events.parceiro_id` (passo 3 de 3 do §3.5 do CLAUDE.md),
depois que os eventos de produção sem parceiro forem resolvidos.

## 1. Por que o parceiro é obrigatório

- **O decreto manda.** O art. 17 exige a transferência pela plataforma oficial, gratuita, com
  histórico guardado por 2 anos. Sem saber qual é a plataforma, a Revende não tem como dizer
  a quem vende onde transferir, nem a quem compra onde o ingresso vai chegar.
- **A garantia depende dele.** Sem saber onde o ingresso troca de titular, não há como
  conferir a entrega nem decidir um estorno. Por isso plataforma fora da lista **não tem
  revenda** (decisão de 2026-12-22).
- **O prazo de entrega depende dele.** Na Sympla a troca de titularidade vai até 24h antes do
  evento; depois disso, um ingresso vendido não tem como ser entregue.
- **O checkout depende dele.** Cada plataforma pede dados diferentes do novo titular.

## 2. Parceiro não é integração

Nenhuma plataforma de ingressos pesquisada oferece API pública para validar ou transferir
ingresso (plano técnico, `revende-planejamento-e2e`). Toda plataforma que vende ingresso é
parceiro, com ou sem acordo; o que muda é **como** a transferência acontece:

| `modo_de_transferencia` | Como funciona | Dá para revalidar? |
|---|---|---|
| `NA_PLATAFORMA` | Quem vende faz a troca de titularidade no app da plataforma, com os dados do comprador. A Revende mostra o passo a passo, e o comprador confirma que recebeu | Não. O que protege é a conta de garantia com a confirmação do comprador (RN 5) |
| `API` | A Revende chama a plataforma, que invalida o código antigo e emite outro para o comprador | Sim: ao publicar e de novo no checkout, como manda a ADR-0007 |
| `NAO_PERMITE` | A plataforma não permite troca de titular | Não se anuncia |

**No começo, todo parceiro é `NA_PLATAFORMA` ou `NAO_PERMITE`.** A revalidação automática
chega parceiro a parceiro, conforme cada integração for homologada (seção 5).

### O caso da Sympla

O que a central de ajuda da Sympla diz, e por que cada ponto vira dado:

| Regra da Sympla | Vira |
|---|---|
| Troca gratuita, ingresso antigo invalidado automaticamente | `modo_de_transferencia = NA_PLATAFORMA` |
| Até 24h antes do início do evento | `transfere_ate_horas_antes = 24` |
| Quem decide se a troca é permitida é o organizador do evento | `events.transferencia_permitida` sobrescreve o parceiro |
| Uma troca por ingresso | ver "Em aberto" |
| Ingresso Sympla Bileto não precisa de troca | ver "Em aberto" |

As regras moram no parceiro, como padrão, e o evento pode sobrescrever o que o organizador
decide.

## 3. Os dados — versão inicial

### `parceiros` — catálogo, como `categorias`

Entram por migration, pela moderação. Não há cadastro pela tela.

| Campo | Para quê |
|---|---|
| `id`, `slug` (único), `nome` | "Sympla", "Eventim" |
| `site_url` | link "abrir na Sympla" no passo a passo |
| `logo_url` | ícone da plataforma no `/anunciar` (V15, 2026-12-23; V16 e V17 passam todas ao ícone do app, quadrado cheio, que a tela mostra sem borda). Caminho no front (`/img/parceiros/sympla.png`, cópia do ícone oficial: as plataformas bloqueiam a imagem usada de fora) ou URL absoluta. Nulo: a tela mostra a inicial. A API omite o campo quando nulo |
| `modo_de_transferencia` | `NA_PLATAFORMA`, `API` ou `NAO_PERMITE` |
| `transfere_ate_horas_antes` | prazo da plataforma para trocar o titular. O anúncio sai da vitrine quando ele passa: depois dele não há como entregar |
| `dados_do_novo_titular` | o que a plataforma exige do comprador (`NOME`, `EMAIL`, `CPF`). É o que o checkout pede |
| `instrucoes_de_transferencia` | o passo a passo que quem vende vê depois da venda |
| `status` | `ATIVO` ou `SUSPENSO` (a plataforma mudou a regra ou saiu do ar). Suspenso não aceita anúncio novo; os ativos continuam |
| `created_at` | — |

### Em `events`

| Campo | Nota |
|---|---|
| `parceiro_id` | **obrigatório**. Quem cria o evento escolhe a plataforma |
| `transferencia_permitida` | nulo = segue o parceiro. `false` quando o organizador proíbe a troca: o evento não aceita anúncio |

O parceiro fica no evento, e não no anúncio: todos os ingressos de um show saem da mesma
plataforma. Se um dia o mesmo evento vender por duas, o campo desce para o anúncio.

### O que **não** entra agora

- **O código do ingresso no anúncio.** Ele funciona como dinheiro e só serve para chamar a
  API do parceiro. Sem API, ninguém o usaria, e a LGPD pede guardar só o necessário.
- **A validade do ingresso.** Nunca é guardada, nem depois (ADR-0007, item 4).

## 4. Os dados — quando entrar o primeiro parceiro com API

| Onde | Campo | Nota |
|---|---|---|
| `parceiros` | `integracao` | nome do adaptador no código. Cada parceiro é um adaptador atrás da mesma porta (ADR-0007, item 5) |
| `parceiros` | `homologado_em`; `status` ganha `EM_HOMOLOGACAO` | ver seção 5 |
| `parceiros` | `contato_tecnico`, `acordo_assinado_em` | relacionamento com a plataforma |
| `events` | `evento_externo_id`, `sincronizado_em` | cópia sincronizada (ADR-0007, item 2) |
| `ticket_listings` | `codigo_do_ingresso_cifrado` | cifrado com chave de ambiente; nunca público, nunca mostrado ao comprador antes do pagamento |

As credenciais da API de cada parceiro ficam nos segredos do ambiente, nunca no banco.

## 5. Homologação de um parceiro

Não há exemplo público disso no Brasil. O mais parecido, lá fora, é o SecureSwap do
TicketSwap, integrado a ticketeiras como Weeztix, Paylogic e Stager: na revenda, o código
antigo é cancelado e o comprador recebe um novo. A Weeztix expõe um endpoint que recebe o
código original e os dados do novo dono e devolve o código novo.

É o mesmo contrato do simulador `ticket-sim` do plano técnico. **Homologar um parceiro é
passar, contra o sandbox dele, na mesma suíte que roda contra o simulador:**

1. `verify` confirma que o código é do titular informado;
2. `transfer` repetido com a mesma chave de idempotência não reemite o ingresso;
3. o código antigo é recusado depois da troca;
4. a troca não tem custo (art. 17);
5. erro vem com motivo: ingresso inexistente, já transferido, fora do prazo, evento que
   proíbe a troca.

Passou, o status vai de `EM_HOMOLOGACAO` para `ATIVO` e o modo, de `NA_PLATAFORMA` para
`API`. O roteiro de homologação vive num documento; no banco ficam só o status e
`homologado_em`.

## 6. Como aparece na tela

- **Anunciar:** a plataforma vem do evento. Se o evento não tem parceiro ativo, ou proíbe a
  troca, a tela diz por que não dá para anunciar.
- **Página do evento e do anúncio:** "Ingresso emitido pela Sympla". Na tela, a plataforma
  **não** é chamada de parceira: com quem não há acordo, a palavra sugere uma relação que não
  existe. "Parceiro" é o nome no modelo.
- **Depois da venda:** quem vende recebe as instruções do parceiro e os dados do comprador
  que aquela plataforma pede.

## 7. Em aberto

| # | Pergunta | Recomendação |
|---|---|---|
| Q1 | ~~Plataforma fora da lista: quem vende fica sem anunciar?~~ | **Decidido em 2026-12-22: sim.** Sem parceiro, a garantia não funciona. Um "minha plataforma não está aqui", que só registra o pedido para a moderação, pode vir depois |
| Q2 | ~~Lista inicial~~ | **Decidido em 2026-12-22:** lista de esboço na V11 — Sympla, Eventim, Ticketmaster, Ingresso.com, Ingresse, Bilheteria Digital, Blueticket e Uhuu. Só a Sympla tem as regras conferidas; nas outras o modo é suposição e prazo, dados do novo titular e instruções ficam nulos. **Antes de mostrar qualquer regra na tela, cada uma precisa ser levantada** |
| Q3 | "Uma troca por ingresso" (Sympla): ingresso que já foi revendido uma vez não troca de novo | Perguntar a quem anuncia se o ingresso já trocou de titular antes, e recusar se sim |
| Q4 | Ingresso que não precisa de troca (Sympla Bileto) | Levantar como ele circula antes de aceitar no fluxo |
| Q5 | Evento que existe em duas plataformas | Não tratar até aparecer; o campo desce para o anúncio |

## Fontes

- [Sympla — Como trocar a titularidade do ingresso](https://www.sympla.com.br/ajuda/360000213486-troca-de-titularidade/205685879-como-trocar-a-titularidade-do-ingresso)
- [Sympla — Troca de titularidade](https://www.sympla.com.br/ajuda/360000213486-troca-de-titularidade)
- [TicketSwap — What makes a resold ticket a Secure Swap?](https://medium.com/ticketswap/what-makes-a-resold-ticket-a-secure-swap-650e6b21cf5e)
- [Weeztix — Swapping (API)](https://docs.weeztix.com/docs/resale/swapping/)
- [Stager — TicketSwap](https://help.stager.co/en/articles/3112105-ticketswap)
- [Paylogic — Secure Swap](https://helpcenter.paylogic.com/portal/en/kb/articles/activate-se)

Ver [[ADR-0007 Eventos de parceiros como cópia sincronizada]] ·
[[Perfil, recebimento e reputação]] (diagrama do modelo inteiro)
