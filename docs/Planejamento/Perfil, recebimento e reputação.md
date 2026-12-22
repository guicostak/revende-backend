---
tags: [planejamento, dominio, identity, pagamento, reputacao]
status: proposta
data: 2026-12-22
---

# Perfil, recebimento e reputação — plano de modelagem

Proposta de modelagem para "Meu perfil", para a conta de recebimento no Asaas e para as
avaliações de compradores. **Nada aqui está implementado.** Cada bloco vira migration e PR
próprios depois que as decisões do fim desta nota forem respondidas.

Fontes:
- o plano técnico ponta a ponta (`revende-planejamento-e2e/plano-tecnico-e2e.md`):
  Asaas com subconta do vendedor, Conta Escrow e split; decisões D2 a D7 e A1 a A13;
- o business plan: RN 1 "confiança do vendedor é metade do produto" e RN 7 "revenda
  transparente";
- os sete motivos da medida da Senacon de 28/10/2026 contra cinco plataformas;
- uma pesquisa de perfis em Mercado Livre, OLX, Enjoei e TicketSwap (seção 4).

## 1. O problema que o perfil resolve

O comprador chega desconfiado. Nos golpes noticiados, ele pagou por Pix a um desconhecido
sem histórico. O perfil existe para responder, antes do preço, a "**posso confiar em quem
está vendendo?**". Um nome sozinho não responde.

Das reclamações que levaram a Senacon a suspender cinco plataformas, três caem no perfil:

| Motivo da Senacon | Dispositivo | O que entra no modelo |
|---|---|---|
| Falta de informação sobre a natureza jurídica de quem vende | Art. 5º, V | `users.person_type` (física ou jurídica), público em todo anúncio |
| Falhas nos canais de denúncia e de reclamação | Art. 5º, VII | tabela `denuncias`, com prazo de resposta registrado |
| Revenda habitual não identificada | Art. 5º, IV | `vendedor_habitual`, calculado a partir dos pedidos |

## 2. Princípio: separar por quem pode ver, não por tabela

A proteção do dado pessoal vem do que sai na resposta, não de onde ele mora. Cada resposta
tem um DTO explícito, e CPF, endereço, telefone e renda nunca entram em DTO público nem em
log (OWASP API3).

| Grupo | Quem vê | Onde mora |
|---|---|---|
| Login, perfil público e dados pessoais | o perfil público, qualquer pessoa; o resto, só a própria pessoa e o processamento do pagamento | `users` |
| Conta no provedor de pagamento | ninguém pela API; só o backend | `contas_de_recebimento` (vendedor) e `users.payment_customer_id` (comprador) |
| Avaliação | qualquer pessoa | colunas em `pedidos`: uma avaliação por pedido |
| Reputação | qualquer pessoa | calculada na consulta, a partir dos pedidos — sem tabela |

**Por que os dados pessoais ficam em `users`, e não numa tabela 1:1 separada.** Seria a
mesma pessoa, com o mesmo ciclo de vida e o mesmo usuário de banco lendo as duas tabelas:
a separação não mudaria quem consegue ler o CPF, e custaria um join. As colunas já existem
em `users` (`cpf`, `phone`, endereço), e o `ActiveUserCache` guarda só id e e-mail, então o
CPF não vai parar na memória da sessão. A anonimização na exclusão é um `UPDATE` nas
mesmas colunas.

A mesma regra vale para tudo que é 1:1 ou "só o último vale": vira coluna de quem é dono.
Tabela própria só para o que é **1:N** ou tem **ciclo de vida próprio**:
- a conta de recebimento passa por análise no Asaas e pode ser recusada;
- a denúncia é aberta e julgada;
- as sessões são várias por pessoa (uma por aparelho), e a detecção de reuso precisa das
  linhas revogadas;
- o pedido, com sua máquina de estados, guardado por 2 anos (Decreto, art. 15).

## 3. As entidades

### `users` — login, perfil público e dados pessoais

Colunas em inglês, como o resto da tabela: o agregado `User` continua em inglês até ser
remodelado ([[ADR-0006 Domínio em português]]). Os valores de domínio continuam em
português (`FISICA`, `JURIDICA`).

**Perfil público**

| Campo | Situação | Nota |
|---|---|---|
| `name` | existe | **nome completo**. Privado: o nome do titular do ingresso sai daqui |
| `display_name` | **novo** | o que aparece em público. Padrão: primeiro nome + inicial ("Ana S.") — decisão P1 |
| `profile_picture_url` | existe | foto. O arquivo fica num storage de objetos, não no banco — decisão P4 |
| `picture_updated_at` | **novo** | invalida cache e serve à moderação |
| `city`, `state` | existem | localização pública, como em OLX e Enjoei. Opcional. O Asaas acha a cidade pelo CEP, então elas não precisam espelhar o endereço |

**Conta**

| Campo | Situação | Nota |
|---|---|---|
| `email_verified` + `email_verified_at` | existe + novo | selo "e-mail confirmado"; exigido para anunciar e comprar |
| `status` + `status_reason` + `status_changed_at` | existe + novo | ver seção 6 |
| `deleted_at` | **novo** | exclusão a pedido (LGPD) por anonimização: o pedido precisa ficar 2 anos (Decreto, art. 15) |
| `terms_version`, `terms_accepted_at` | **novo** | ver "Aceite dos termos", abaixo |
| `password_reset_token_hash`, `password_reset_expires_at`, `password_reset_requested_at` | **novo** | substituem a tabela `password_reset_tokens`: um pedido novo já invalida os links anteriores, então só o último link vale. `requested_at` garante o intervalo de 1 minuto entre pedidos; usar o link limpa as três |
| `payment_customer_id` | **novo** | id do cliente no Asaas (`cus_...`), criado na primeira compra e reaproveitado — sem ele, cada compra criaria um cliente duplicado lá. Vira tabela se entrar um segundo provedor |

**Dados pessoais** — pedidos **no momento em que viram necessários**, nunca no cadastro
(nota do front `docs/negocio`, decisão de 2026-12-22):
- o comprador informa o CPF no checkout;
- o vendedor preenche tudo no último passo antes de publicar.

| Campo | Situação | Para quê | Quem precisa |
|---|---|---|---|
| `person_type` | **novo** | `FISICA` ou `JURIDICA` — público no anúncio (art. 5º, V) | vendedor |
| `cpf` → `cpf_cnpj` | existe, renomeada | Asaas: `cpfCnpj` da subconta e do cliente da cobrança; único quando preenchido | comprador e vendedor |
| `birth_date` | **novo** | Asaas: `birthDate` (pessoa física) | vendedor PF |
| `company_name`, `company_type` | **novo** | Asaas: `companyType` (pessoa jurídica) | vendedor PJ — decisão P2 |
| `phone` | existe | Asaas: `mobilePhone`, obrigatório | vendedor |
| `monthly_income` | **novo** | Asaas: `incomeValue`, obrigatório — sem ele a subconta não é criada | vendedor |
| `zip_code`, `street`, `number`, `complement`, `district` | existem | Asaas: `postalCode`, `address`, `addressNumber`, `province` | vendedor |

`pix_key` e `pix_key_type` saem de `users` e vão para a conta de recebimento: só fazem
sentido quando existe para onde sacar.

Os campos obrigatórios do Asaas vêm da referência de `POST /v3/accounts`. A hipótese H6
do spike F1 confirma se bastam.

### `contas_de_recebimento` — a subconta do vendedor no Asaas

O nome é agnóstico ao provedor, porque a porta de pagamento é agnóstica (decisão D7).

| Campo | Nota |
|---|---|
| `id`, `user_id` (único) | uma conta de recebimento por pessoa |
| `provedor` | `ASAAS` |
| `conta_externa_id` | id da subconta |
| `carteira_id` | `walletId`, usado no split da cobrança |
| `chave_api_cifrada` | a apiKey da subconta só aparece na criação e não pode ser recuperada depois. Se o fluxo precisar dela (o plano consulta a garantia com ela), fica cifrada com chave de ambiente — decisão P5 |
| `status` | `PENDENTE` → `EM_ANALISE` → `APROVADA` ou `RECUSADA` (fluxo de aprovação do Asaas) |
| `motivo_recusa` | o que o Asaas devolveu, para mostrar o que corrigir |
| `garantia_ativada` | Conta Escrow ligada, com `daysToExpire` 10 (decisão A4) |
| `chave_pix`, `tipo_chave_pix` | para onde vai o saque — decisão P6 |
| `criada_em`, `aprovada_em` | — |

**O selo de identidade verificada sai daqui:** conta `APROVADA` quer dizer que o Asaas fez
a verificação de identidade (KYC). Não precisamos de fluxo próprio de documento e selfie,
como o da OLX.

### Avaliação — parte do pedido

Quem avalia avalia **o pedido**: uma avaliação por pedido, feita pelo comprador, sobre o
vendedor daquele pedido. Por isso ela mora em colunas de `pedidos`, e não numa tabela
própria. Só existe depois de um pedido real, o que impede avaliação falsa e a diferencia de
um depoimento (a regra 4 do front proíbe depoimento).

| Coluna em `pedidos` | Nota |
|---|---|
| `nota` | 1 a 5, `CHECK` no banco; nula enquanto não avaliado |
| `comentario` | até 500 caracteres, opcional |
| `ingresso_funcionou` | `SIM`, `NAO` ou nulo — o fato que importa para ingresso; decisão P7 |
| `avaliado_em` | só depois de `RELEASED` ou da liberação por prazo; até 30 dias depois |
| `resposta_do_vendedor`, `respondida_em` | uma resposta pública, como no Mercado Livre |
| `avaliacao_oculta`, `motivo_ocultacao` | denúncia procedente esconde a avaliação, sem apagar |

Quem avaliou e quem foi avaliado não precisam de coluna: são o comprador e o vendedor do
próprio pedido.

Só o comprador avalia, por decisão (P3). O comprador paga antes, para a conta de garantia,
então o comportamento dele não é risco para o vendedor. Isso evita o "eu avalio bem se
você avaliar bem".

### Datas do pedido — colunas, sem tabela de histórico

O fluxo do pedido é linear e cada estado acontece no máximo uma vez, então uma data por
estado conta a mesma história que uma tabela de histórico. O decreto pede que os dados da
transação existam por 2 anos (art. 15) e que a transferência fique registrada com o novo
titular (art. 17), não que morem numa tabela de log: a linha do pedido, nunca apagada, cumpre.

| Coluna em `pedidos` | Quando é preenchida |
|---|---|
| `criado_em` | checkout |
| `pago_em` | webhook de pagamento do Asaas |
| `expirado_em` | Pix não pago no prazo |
| `transferido_em`, `novo_titular` | ingresso transferido (art. 17) |
| `tentativas_de_transferencia`, `ultimo_erro` | transferência que falha e é repetida |
| `liberado_em` | garantia liberada ao vendedor |
| `estornado_em`, `motivo_estorno` | estorno |

**Quando vira tabela:** quando a disputa (`DISPUTED`) entrar. Ela tem idas e vindas —
reclamação, resposta, decisão —, e aí a linha do tempo passa a ser 1:N. No piloto a disputa
fica só modelada (decisão A10 do plano técnico).

Os eventos recebidos por webhook continuam com registro próprio, com índice único no id do
evento, para ignorar repetição. É do módulo de pagamento (F4), não do perfil.

### Reputação — calculada, sem tabela

A reputação é o resumo dos pedidos de um vendedor, e não um dado novo: sai de uma consulta
sobre `pedidos` com índice por vendedor.

| O que aparece | Como sai |
|---|---|
| Vendas concluídas | pedidos `RELEASED` do vendedor — o "histórico" da RN 1 |
| Média e número de avaliações | `AVG(nota)` e `COUNT(nota)` dos pedidos com avaliação visível |
| Estornos por falha do vendedor | pedidos `REFUNDED` por ingresso que não chegou (RN 5) |
| Ingressos que não funcionaram | pedidos com `ingresso_funcionou = NAO` |
| Vendedor habitual | regra A13: N pedidos concluídos em 30 dias, com o número vindo do parecer jurídico |

**Mostrar a média só a partir de N avaliações** (o Mercado Livre liga o termômetro com 10
vendas). Abaixo disso, mostra "3 vendas concluídas", e não uma média de 5,0 com uma nota só.

**Quando vira tabela:** se a consulta pesar na vitrine, que mostra a reputação em todo card.
Aí entra um modelo de leitura atualizado junto com o pedido, como a vitrine
([[ADR-0004 Vitrine como modelo de leitura]]). Com o volume de hoje, guardar a conta pronta
só cria a chance de ela divergir dos pedidos.

### `denuncias` — o canal que a Senacon cobrou

| Campo | Nota |
|---|---|
| `id`, `denunciante_id` | exige login: denúncia anônima vira ferramenta de assédio |
| `alvo_tipo`, `alvo_id` | `ANUNCIO`, `USUARIO` ou `AVALIACAO` (aponta para o pedido avaliado) |
| `motivo` | `INGRESSO_FALSO`, `PRECO_ABUSIVO`, `AUTOMACAO`, `CONTATO_FORA_DA_PLATAFORMA`, `OFENSA`, `OUTRO` |
| `descricao` | até 1.000 caracteres |
| `status` | `ABERTA` → `EM_ANALISE` → `PROCEDENTE` ou `IMPROCEDENTE` |
| `resposta`, `respondida_em`, `criada_em` | o decreto pede "resposta célere": o prazo fica medido |

Depende de um papel de moderação, que ainda não existe ([[RN-010 Quem pode cadastrar evento]]).

### Aceite dos termos — duas colunas, sem tabela

`users.terms_version` (ex.: `2027-01`) e `users.terms_accepted_at`. Quando a versão muda —
vai mudar pelo menos quando a Revende passar a intermediar o pagamento —, quem está na versão
antiga vê "Atualizamos os termos" e aceita de novo. Destrava a frase "Ao criar sua conta,
você concorda com os Termos de Uso e a Política de Privacidade", pendente no front.

Um aceite só cobre os dois documentos: pela LGPD, a base legal do cadastro é a execução do
contrato (art. 7º, V), não o consentimento, e a política de privacidade informa, não pede
"de acordo".

A versão que regia uma compra fica no próprio pedido (`pedidos.versao_termos`): numa
disputa, a pergunta é "que regra valia nesta compra?".

**Quando vira tabela:** se entrar consentimento de verdade — e-mail de marketing, por
exemplo —, que precisa ser opcional, revogável e comprovável, com histórico de aceite e
revogação (LGPD, art. 8º).

### `refresh_tokens` — duas colunas para "sessões ativas"

`dispositivo` (resumo do User-Agent: "Chrome no macOS") e `ultimo_uso_em`. Com elas, a tela
de segurança lista as sessões e encerra as outras. O endpoint de saída de uma sessão já
existe.

## 4. O que outros marketplaces mostram, e se entra

| Recurso | Quem tem | Entra? | Por quê |
|---|---|---|---|
| Reputação por métricas (reclamações, cancelamentos, atrasos) com níveis | Mercado Livre (termômetro, MercadoLíder) | **Sim, a base**; os níveis ficam para depois | as métricas saem dos pedidos; nível sem volume é rótulo vazio |
| Nota de 1 a 5 com número de avaliações | Enjoei, OLX, Mercado Livre | **Sim** | colunas no pedido |
| Resposta do vendedor à avaliação | Mercado Livre | **Sim** | barata, e dá ao vendedor honesto como se defender |
| Selo de identidade verificada (documento + selfie) | OLX | **Sim, pelo Asaas** | o KYC da subconta já faz isso; fluxo próprio seria duplicado |
| "Na plataforma desde" | sinal citado por OLX e Serasa | **Sim** | já existe (`created_at`) |
| Cidade no perfil | OLX, Enjoei | **Sim, opcional** | ajuda pouco em ingresso digital, e não custa nada |
| Anúncios ativos no perfil | todos | **Sim** | consulta sobre `ticket_listings`, sem tabela nova |
| Tempo de resposta | marketplaces com chat | **Não, por ora** | não há canal de mensagem (D-06 do Canvas) |
| Bio / descrição da loja | Enjoei | **Não** | é o caminho mais curto para tirar a conversa da plataforma ("me chama no zap"), onde acontecem os golpes |
| Seguidores | Enjoei | **Não** | quem revende ingresso vende de vez em quando; não forma público |
| @apelido com URL própria | Enjoei, Mercado Livre | **Não** | `display_name` + id bastam; apelido único pede moderação de nome |
| Favoritos / "avise-me quando aparecer ingresso" | Mercado Livre, Enjoei | **Depois, fora do perfil** | ótimo para ingresso, mas é recurso de evento (`alertas_de_evento`) |
| Preferências de notificação | todos | **Depois** | entra junto com os e-mails de pedido |

O TicketSwap diz verificar quem vende e quem compra, mas tem reclamação pública justamente
de vendedor com ingresso falso e de suporte fraco. A lição para nós: selo sem pedido real
por trás não segura golpe. A garantia do pagamento e a avaliação ligada a pedido seguram.

## 5. As telas que saem disso

**Perfil público** (`/vendedor/[id]`, sem indexação no começo — decisão P8):
- foto ou inicial, nome de exibição, cidade, "na Revende desde";
- selos: e-mail confirmado, identidade verificada, pessoa física ou jurídica;
- vendas concluídas; média e avaliações, a partir de N;
- anúncios ativos e o botão "Denunciar".

**Minha conta**, por seções:
1. **Perfil público** — foto, nome de exibição, cidade, com prévia de "como compradores te
   veem".
2. **Dados pessoais** — preenchidos aqui ou no fluxo de anunciar e de comprar.
3. **Recebimento** — status da conta no Asaas, o que corrigir se recusada, chave Pix.
4. **Segurança** — trocar senha, sessões ativas, confirmar e-mail.
5. **Privacidade** — termos aceitos, baixar meus dados, excluir conta.
6. **Avaliações recebidas** — com a resposta do vendedor.

## 6. Bloqueio de conta

Hoje `status = BLOCKED` existe e **nada o aciona**: não há motivo, tela nem papel de
moderação. A proposta:
- **Motivos possíveis:** denúncia procedente de ingresso falso, estornos repetidos por falha
  do vendedor, conta de recebimento recusada por fraude e automação (art. 5º, VI).
- **Quem decide:** moderação, a partir de `denuncias`. Bloqueio nunca é automático por
  métrica: uma regra automática errada tranca vendedor honesto.
- **O que guarda:** `status_reason` e `status_changed_at`. Se precisar de histórico (o
  decreto pede 2 anos para pedido, não para conta), entra uma tabela de eventos da conta.
- **O que a pessoa vê:** continua a mesma mensagem de senha errada no login, até haver
  canal de recurso. Com canal, "Sua conta está suspensa. Fale com a gente em…".

## 7. Ordem sugerida

| # | Bloco | Depende de |
|---|---|---|
| 1 | Perfil público: `display_name`; `city` e `state` editáveis; upload de foto | P1, P4 |
| 2 | `terms_version` e `terms_accepted_at` + páginas de termos e privacidade | texto jurídico |
| 3 | Sessões ativas (colunas em `refresh_tokens`) | — |
| 3b | `password_reset_tokens` → três colunas em `users` | — |
| 4 | Dados pessoais: colunas novas em `users` e `cpf` → `cpf_cnpj` | P2 |
| 5 | `contas_de_recebimento` + onboarding no Asaas | spike F1 (H6), P5, P6 |
| 6 | `pedidos` (plano F5) | F4 |
| 7 | Avaliação (colunas em `pedidos`) + reputação calculada | pedido |
| 8 | `denuncias` + papel de moderação | papel `ADMIN` |

Os blocos 1 a 3b não dependem de pagamento e podem começar já.

## 8. Decisões em aberto

| # | Pergunta | Recomendação |
|---|---|---|
| P1 | Nome público completo ou "Ana S."? | "Ana S." — o nome completo só serve ao titular do ingresso |
| P2 | Pessoa jurídica entra agora? | Não no piloto: só pessoa física. O campo `person_type` já nasce, porque o decreto obriga a mostrar |
| P3 | O vendedor avalia o comprador? | Não — o comprador paga antes, para a garantia |
| P4 | Onde ficam as fotos? | Storage de objetos fora do Render (Cloudflare R2 ou similar): o plano gratuito do Render não tem disco persistente |
| P5 | Guardar a apiKey da subconta? | Só se o spike F1 mostrar que é necessária; nesse caso, cifrada |
| P6 | O saque sai por chave Pix nossa ou pelo app do Asaas? | Depende do F1 |
| P7 | Avaliar antes ou depois do evento? | Nota e comentário logo após a liberação; "o ingresso funcionou?" só depois da data do evento |
| P8 | Perfil público indexado no Google? | Não no começo: pouco conteúdo e exposição de pessoa física |

Ver [[Usuário]], [[Contexto Identity]], [[Desenho de Agregados]],
[[RN-014 Plataforma não intermedia pagamento]] (superada quando a ADR de pagamento for
aceita) e [[Perguntas em Aberto]].

## 9. Diagrama de entidades

O que é novo está marcado como `"novo"`; `pedidos` vem do plano F5. Versão em SVG para dar zoom: ![[modelo-de-dados.svg]]

`parceiros` vem de [[Parceiros e transferência do ingresso]].

```mermaid
erDiagram
    users ||--o| contas_de_recebimento : "recebe por"
    users ||--o{ refresh_tokens : "sessões"
    users ||--o{ events : "cadastra"
    users ||--o{ ticket_listings : "vende"
    users ||--o{ pedidos : "compra"
    users ||--o{ denuncias : "denuncia"
    categorias ||--o{ events : "classifica"
    parceiros ||--o{ events : "emite"
    events ||--o{ ticket_listings : "tem"
    ticket_listings ||--o{ pedidos : "vendido em"

    users {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar name "nome completo, privado"
        varchar display_name "novo"
        varchar profile_picture_url
        varchar city "público"
        varchar state "público"
        varchar status
        boolean email_verified
        varchar person_type "novo"
        varchar cpf_cnpj UK "privado"
        date birth_date "novo, privado"
        varchar phone "privado"
        numeric monthly_income "novo, privado"
        varchar zip_code "privado"
        varchar street "privado"
        varchar terms_version "novo"
        timestamptz terms_accepted_at "novo"
        timestamptz deleted_at "novo"
        varchar payment_customer_id "novo"
        varchar password_reset_token_hash "novo"
        timestamptz password_reset_expires_at "novo"
        timestamptz password_reset_requested_at "novo"
        timestamptz created_at
    }
    contas_de_recebimento {
        bigint id PK
        bigint user_id FK,UK
        varchar provedor
        varchar conta_externa_id
        varchar carteira_id
        varchar status
        boolean garantia_ativada
        varchar chave_pix
    }
    denuncias {
        bigint id PK
        bigint denunciante_id FK
        varchar alvo_tipo
        bigint alvo_id
        varchar motivo
        varchar status
    }
    pedidos {
        bigint id PK
        bigint anuncio_id FK
        bigint comprador_id FK
        varchar status
        numeric valor
        numeric taxa
        varchar versao_termos
        timestamptz criado_em
        timestamptz pago_em
        timestamptz expirado_em
        timestamptz transferido_em
        varchar novo_titular
        int tentativas_de_transferencia
        timestamptz liberado_em
        timestamptz estornado_em
        varchar motivo_estorno
        smallint nota "avaliação"
        varchar comentario "avaliação"
        varchar ingresso_funcionou "avaliação"
        timestamptz avaliado_em "avaliação"
        varchar resposta_do_vendedor "avaliação"
        boolean avaliacao_oculta "avaliação"
    }
    events {
        bigint id PK
        bigint categoria_id FK
        bigint parceiro_id FK "novo, obrigatório"
        bigint created_by FK
        varchar name
        timestamptz starts_at
        boolean transferencia_permitida "novo, nulo = segue o parceiro"
    }
    parceiros {
        bigint id PK
        varchar slug UK
        varchar nome
        varchar site_url
        varchar modo_de_transferencia "NA_PLATAFORMA, API, NAO_PERMITE"
        int transfere_ate_horas_antes
        varchar dados_do_novo_titular
        text instrucoes_de_transferencia
        varchar status "ATIVO, SUSPENSO"
    }
    ticket_listings {
        bigint id PK
        bigint event_id FK
        bigint seller_id FK
        numeric price
        numeric original_price
        varchar status
    }
    categorias {
        bigint id PK
        varchar slug UK
    }
    refresh_tokens {
        bigint id PK
        bigint user_id FK
        boolean persistent
        varchar dispositivo "novo"
    }
```

`login_failures` fica fora do diagrama: não tem chave estrangeira, porque guarda só o hash
de e-mail + IP.

## Referências da pesquisa (22/12/2026)

- Mercado Livre — [reputação de vendedores (documentação para desenvolvedores)](https://developers.mercadolivre.com.br/pt-br/reputacao-de-vendedores);
  [reputação no blog do Mercado Pago](https://www.mercadopago.com.br/blog/reputacao-vendedor-mercado-livre-avaliacoes)
- OLX — [perfil verificado com documento e selfie (TI Inside)](https://www.tiinside.com.br/en/18/06/2024/olx-offers-free-identity-and-vehicle-history-verification-to-protect-its-users/);
  [sinais de confiança no perfil (Serasa)](https://www.serasa.com.br/premium/blog/golpe-olx-voce-sabe-como-se-proteger-na-plataforma/)
- Enjoei — [perfil com foto, localização e nota (Olhar Digital)](https://olhardigital.com.br/2023/04/13/internet-e-redes-sociais/o-que-e-e-como-funciona-o-enjoei-site-de-produtos-usados/)
- TicketSwap — [reclamações públicas (Portal da Queixa)](https://portaldaqueixa.com/brands/ticketswap)
- Asaas — [criar subconta](https://docs.asaas.com/reference/criar-subconta);
  [fluxo de aprovação de subcontas](https://docs.asaas.com/docs/detalhamento-do-fluxo-de-aprova%C3%A7%C3%A3o-de-subcontas)
