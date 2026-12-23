---
tags: [arquitetura, infraestrutura]
---

# Implantação no Render

Onde a API roda hoje, fora da máquina de quem desenvolve: **Render** (aplicação) +
**Neon** (Postgres), os dois no plano gratuito. É ambiente de **testes** — serve o
`revende.net` enquanto não há tráfego que justifique pagar nuvem.

- URL: `https://revende-backend.onrender.com`
- Configuração declarada em [`render.yaml`](../../render.yaml), na raiz do repositório.
- Criado em 2026-12-22.

## Por que saiu do Cloud Run

O projeto do GCP (`citric-proxy-506900-k8`) está com o **faturamento desligado** desde
2026-11-27: o Cloud Run responde "billing is disabled for this project" a toda requisição.
A última revisão publicada lá era de 2026-08-31, anterior ao `SecurityConfig`, e por isso
respondia 401 com HTTP Basic em toda rota.

Reativar o faturamento é decisão de quem paga a conta. Enquanto isso, o Render serve sem
cartão.

> [!warning] O job `deploy` da pipeline ainda aponta para o Cloud Run
> Um commit com `#deployuat` na `main`, ou um disparo manual, publica a imagem no Artifact
> Registry e tenta o Cloud Run — e falha enquanto o faturamento estiver desligado. O Render
> **não** depende desse job: ele constrói pelo `Dockerfile` a cada push verde na `main`.

## Como o serviço está configurado

| Item | Valor | Por quê |
|---|---|---|
| Região | Ohio | Mesma do Neon (AWS us-east-2) |
| Plano | Free — 512 MB, 0,1 CPU | Testes, custo zero |
| Build | `Dockerfile` da raiz, branch `main` | A mesma imagem do Cloud Run |
| Auto-deploy | Depois que a pipeline do GitHub passa | Nada vai ao ar sem validação, testes e quality gate |
| Health check | `/actuator/health` | Sem sonda de SMTP: e-mail fora não derruba a API |
| `DB_URL` | host **direto** do Neon, `sslmode=require` | O Flyway usa advisory lock de sessão; o pooler (`-pooler`) não garante |
| `DB_PASSWORD` | só no painel | Segredo não entra no repositório |
| `REVENDE_JWT_SECRET` | gerado pelo Render | Ninguém precisa conhecer o valor |
| `CORS_ALLOWED_ORIGINS` | `https://revende.net` | `www` redireciona para o domínio raiz |
| `RESEND_API_KEY` | só no painel | O plano gratuito bloqueia SMTP (25, 465 e 587 desde 26/09/2025): o e-mail sai pela API HTTPS do Resend, plano gratuito (100 por dia). O domínio é verificado com registros no DNS da GoDaddy |
| `EMAIL_CONFIRMATION_URL` | `https://revende.net/confirmar-email` | Página do front que recebe o link |
| `JAVA_OPTS` | heap a 60%, metaspace 128 MB, JIT só C1 | Cabe nos 512 MB e sobe mais rápido com CPU fracionada |
| `SPRING_FLYWAY_LOCATIONS` | `classpath:db/migration,classpath:db/demo` | Liga a vitrine de demonstração — ver abaixo |

O front lê a URL da API de `NEXT_PUBLIC_API_URL`, configurada na Vercel. Ela é embutida no
build: trocar o endereço da API exige republicar o front.

## Limites do plano gratuito

- **O serviço dorme depois de 15 minutos sem requisição.** A primeira chamada seguinte
  espera o Spring subir de novo — cerca de 1 a 2 minutos com 0,1 CPU. Nesse intervalo a
  home do `revende.net` mostra "Não foi possível carregar os anúncios".
- 750 horas de instância por mês, somadas entre os serviços gratuitos do workspace.
- O Neon gratuito arquiva o branch depois de um tempo parado; ele volta sozinho na primeira
  conexão, com alguns segundos a mais.

## Vitrine de demonstração

Sem anúncio de verdade, o `revende.net` mostraria uma vitrine vazia, e ninguém conseguiria
avaliar o design. A pasta **`db/demo`** acrescenta uma vitrine fictícia, porém realista:
27 eventos em 12 capitais e cidades, todas as categorias, 10 vendedores com tempos de conta
diferentes e 68 anúncios (dois já vendidos ou cancelados).

- Arquivo: `src/main/resources/db/demo/R__dados_de_demonstracao.sql`. Sem perfil do
  Spring: o Render acrescenta a pasta às do Flyway pela variável `SPRING_FLYWAY_LOCATIONS`.
  Local e testes não leem essa pasta. Não é o mesmo seed do perfil `local`.
- **Roda de novo a cada vez que a aplicação sobe** (`${flyway:timestamp}` muda o checksum):
  as datas andam junto com o calendário, e qualquer teste feito nesses anúncios volta ao
  estado inicial. Como o plano gratuito dorme e acorda várias vezes por dia, a vitrine
  nunca envelhece. O `DemoSeedTest` garante as duas coisas.
- Ids a partir de 100001; ninguém consegue entrar como esses vendedores (senha descartada,
  e-mail em `.invalid`).
- Eventos, artistas, times e vendedores são inventados; os locais existem.

> [!warning] Antes do primeiro anúncio de verdade
> Tire `SPRING_FLYWAY_LOCATIONS` do painel e do `render.yaml` e apague os
> ids >= 100001 de `ticket_listings`, `events` e `users`, nesta ordem. Anúncio fictício ao
> lado de anúncio real engana quem compra.

## Mudar alguma coisa

1. Altere no painel do Render (Environment, Settings).
2. Repita a mudança no `render.yaml`, no mesmo PR que a justifica.
3. Segredo novo entra no `render.yaml` só como `sync: false`, sem valor.

Para o Render passar a ler o arquivo sozinho, o serviço precisa ser ligado a um
**Blueprint** no painel (New → Blueprint, apontando para este repositório). Enquanto isso
não acontece, o painel é a fonte da verdade.

## Quando sair daqui

Quando houver venda de verdade, o serviço dormir deixa de ser aceitável. As saídas são o
plano pago do Render (sem hibernação) ou voltar ao Cloud Run com faturamento ligado — o
job `deploy` da pipeline já está pronto para isso.

Relacionado: [[Dívidas Técnicas]] · [[CLAUDE]]
