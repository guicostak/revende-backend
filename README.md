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

## E-mail (recuperação de senha)

Os e-mails saem por SMTP. Localmente, `docker compose up mail` sobe o **Mailpit**, que
captura tudo sem entregar: caixa de entrada em `http://localhost:8025`. Os defaults já
apontam para ele.

| Variável | Para quê | Padrão |
|---|---|---|
| `MAIL_HOST` / `MAIL_PORT` | servidor SMTP | `localhost` / `1025` |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | credenciais do provedor | vazio |
| `MAIL_SMTP_AUTH` / `MAIL_STARTTLS` | ligar em produção | `false` |
| `MAIL_FROM` | remetente | `Revende <nao-responda@revende.net>` |
| `PASSWORD_RESET_URL` | página do frontend que recebe o token | `http://localhost:3000/redefinir-senha` |
| `PASSWORD_RESET_EXPIRATION_MS` | validade do link | 30 min |
| `PASSWORD_RESET_COOLDOWN_MS` | intervalo entre pedidos da mesma conta | 1 min |

> Em produção, sem SMTP configurado, o pedido continua respondendo 204, mas o e-mail não
> sai — a falha aparece só no log. Configure o provedor antes de divulgar a função.

## Endpoints

| Método | Rota | Auth | Descrição |
|--------|------|------|-----------|
| POST | `/api/auth/register` | público | Cria conta (retorna JWT) |
| POST | `/api/auth/login` | público | Login (retorna JWT) |
| POST | `/api/auth/refresh` | público | Troca o refresh token por uma sessão nova |
| POST | `/api/auth/logout` | público | Revoga o refresh token desta sessão (sempre 204) |
| POST | `/api/auth/forgot-password` | público | Envia link de redefinição de senha (sempre 204) |
| POST | `/api/auth/reset-password` | público | Troca a senha com o token do link (204) |
| GET | `/api/categorias` | público | Categorias de evento, na ordem de exibição |
| GET | `/api/parceiros` | público | Plataformas que emitem ingresso e aceitam revenda, em ordem alfabética |
| GET | `/api/events` | público | Eventos futuros, paginado (`?city=` `?name=`, somados) |
| GET | `/api/events/{id}` | público | Detalhe do evento, inclusive passado; traz `parceiro` e `aceitaAnuncio` |
| POST | `/api/events` | JWT | Cria evento (data futura, `parceiro` obrigatório; registra quem criou) |
| GET | `/api/listings` | público | Vitrine paginada: ativos de evento futuro (`?eventId=` `?city=` `?q=` `?categoria=<slug>`; `?onePerEvent=true` deixa só o mais barato de cada evento, com `eventOfferCount`) |
| GET | `/api/listings/cities` | público | Cidades com anúncio na vitrine |
| GET | `/api/listings/{id}` | público | Detalhe do anúncio, em qualquer situação |
| GET | `/api/listings/me` | JWT | Meus anúncios, paginado, em qualquer situação |
| POST | `/api/listings` | JWT | Publica ingresso para revenda |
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
