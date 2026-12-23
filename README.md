# Revende · Backend

API REST do **Revende**, um marketplace de revenda de ingressos (estilo Sympla).
Spring Boot 3 · Java 21 · Maven · Spring Security (JWT) · JPA · PostgreSQL · Flyway.

## Rodando

Requer **Java 21**, **Maven** e Docker (para o Postgres local).

```bash
docker compose up -d db mail                         # Postgres e Mailpit
mvn spring-boot:run -Dspring-boot.run.profiles=local # API em http://localhost:8080
```

O perfil `local` carrega **dados de exemplo** (`db/seed`): quatro vendedores (dois com
foto), nove eventos (um já passado, metade com foto) e quinze anúncios em todas as
situações. Ninguém entra como esses vendedores. Para testar à mão, há uma conta sem
anúncios: **`teste@revende.local`**, senha **`revende-teste`** — só existe no banco local.
As datas são
relativas ao dia em que o banco foi criado; para renovar, recrie o volume
(`docker compose down -v`). Produção e testes nunca leem essa pasta.

A pasta `db/demo` é outra coisa: uma vitrine fictícia e maior — 27 eventos, 68 anúncios —
que só o ambiente de testes do Render lê, por `SPRING_FLYWAY_LOCATIONS`, para o site ter o
que mostrar. Ela se reaplica a cada vez que a aplicação sobe. Ver `docs/Arquitetura/Implantação no Render.md`.

> **Segredo JWT:** em produção defina `REVENDE_JWT_SECRET` (≥ 32 bytes). Sem a variável,
> a aplicação usa um valor padrão **apenas para desenvolvimento**.

## E-mail (confirmação de e-mail e recuperação de senha)

Com `RESEND_API_KEY` definida, os e-mails saem pela **API do Resend**, por HTTPS. É o caso de
produção: o plano gratuito do Render bloqueia as portas de SMTP (25, 465 e 587).

Sem a chave, saem por SMTP. Localmente, `docker compose up mail` sobe o **Mailpit**, que
captura tudo sem entregar: caixa de entrada em `http://localhost:8025`. Os defaults já
apontam para ele.

| Variável | Para quê | Padrão |
|---|---|---|
| `MAIL_HOST` / `MAIL_PORT` | servidor SMTP | `localhost` / `1025` |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | credenciais do provedor | vazio |
| `MAIL_SMTP_AUTH` / `MAIL_STARTTLS` | ligar em produção | `false` |
| `RESEND_API_KEY` | liga o envio pelo Resend; só no painel do Render | vazio (usa SMTP) |
| `MAIL_FROM` | remetente | `Revende <nao-responda@revende.net>` |
| `EMAIL_CONFIRMATION_URL` | página do frontend que confirma o e-mail | `http://localhost:3000/confirmar-email` |
| `EMAIL_CONFIRMATION_EXPIRATION_MS` | validade do link de confirmação | 48 h |
| `EMAIL_CONFIRMATION_COOLDOWN_MS` | intervalo entre dois envios para a mesma conta | 1 min |
| `PASSWORD_RESET_URL` | página do frontend que recebe o token | `http://localhost:3000/redefinir-senha` |
| `PASSWORD_RESET_EXPIRATION_MS` | validade do link | 30 min |
| `PASSWORD_RESET_COOLDOWN_MS` | intervalo entre pedidos da mesma conta | 1 min |

> Se o envio falhar, a resposta não muda (o envio é assíncrono): a falha aparece só no
> log, com o status do provedor e sem destinatário nem link.

## Endpoints

| Método | Rota | Auth | Descrição |
|--------|------|------|-----------|
| POST | `/api/auth/register` | público | Cria conta (retorna JWT) |
| POST | `/api/auth/login` | público | Login (retorna JWT) |
| POST | `/api/auth/refresh` | público | Troca o refresh token por uma sessão nova |
| POST | `/api/auth/logout` | público | Revoga o refresh token desta sessão (sempre 204) |
| POST | `/api/auth/forgot-password` | público | Envia link de redefinição de senha (sempre 204) |
| POST | `/api/auth/reset-password` | público | Troca a senha com o token do link (204) |
| POST | `/api/auth/confirm-email` | público | Confirma o e-mail com o token do link (204; 400 se inválido ou vencido) |
| GET | `/api/me` | JWT | A conta de quem está logado: nome, nome público ("Ana S."), e-mail confirmado, cidade, desde quando |
| POST | `/api/me/email-confirmation` | JWT | Manda um link novo de confirmação (204; 429 se o último saiu há menos de 1 min) |
| GET | `/api/categorias` | público | Categorias de evento, na ordem de exibição |
| GET | `/api/parceiros` | público | Plataformas que emitem ingresso e aceitam revenda, em ordem alfabética |
| GET | `/api/events` | público | Eventos futuros, paginado (`?city=` e `?q=`, somados; `q` procura cada palavra no nome, local e cidade, sem acento; `?parceiro=` filtra pela plataforma do ingresso; `?ordem=relevancia` põe primeiro quem tem mais gente vendendo, senão por data) |
| GET | `/api/events/{id}` | público | Detalhe do evento, inclusive passado; traz `parceiro` e `aceitaAnuncio` |
| GET | `/api/events/{id}/tipos-de-ingresso` | público | Os tipos de ingresso que o evento vende, na ordem dele |
| POST | `/api/events` | JWT | Cria evento (data futura, `parceiro` obrigatório; `tiposDeIngresso` opcional, senão Inteira e Meia-entrada; registra quem criou) |
| GET | `/api/listings` | público | Vitrine paginada: ativos de evento futuro (`?eventId=` `?city=` `?q=` `?categoria=<slug>`; `?onePerEvent=true` deixa só o mais barato de cada evento, com `eventOfferCount`) |
| GET | `/api/listings/cities` | público | Cidades com anúncio na vitrine |
| GET | `/api/listings/{id}` | público | Detalhe do anúncio, em qualquer situação |
| GET | `/api/listings/me` | JWT | Meus anúncios, paginado, em qualquer situação |
| POST | `/api/listings` | JWT | Publica ingresso para revenda (`tipoDeIngressoId`, do mesmo evento) |
| PATCH | `/api/listings/{id}/sold` | JWT (dono) | Marca como vendido |
| DELETE | `/api/listings/{id}` | JWT (dono) | Cancela anúncio |

Envie o token em `Authorization: Bearer <token>`.

Toda lista pública é paginada: `?page=` (a partir de 0) e `?size=` (padrão 24, máximo 60).
A resposta é `{ content, page, size, totalElements, totalPages }`, com ordenação fixa
definida pela API — data do evento, depois preço.

## Estrutura

Hexagonal, um pacote por contexto — ver `CLAUDE.md` §1.

```
com.revende.backend
├── identity      contas, sessão e recuperação de senha
├── catalog       eventos
├── marketplace   anúncios de ingresso
└── shared        segurança, paginação, relógio e contrato de erro
```

## Próximos passos sugeridos

- Entidade `Order`/`Purchase` para concretizar a compra
- Pagamento (Pix / cartão)
- Upload de imagem do evento
- Avaliações de vendedor
- Filtros avançados (data, categoria, faixa de preço)
