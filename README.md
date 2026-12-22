# Revende · Backend

API REST do **Revende**, um marketplace de revenda de ingressos (estilo Sympla).
Spring Boot 3 · Java 21 · Maven · Spring Security (JWT) · JPA · H2 (PostgreSQL opcional).

## Rodando

Requer **Java 21** e **Maven**.

```bash
cd revende-backend
mvn spring-boot:run
```

API em `http://localhost:8080`. O banco H2 sobe **vazio** a cada start:

> **Segredo JWT:** em produção defina `REVENDE_JWT_SECRET` (≥ 32 bytes). Sem a variável,
> a aplicação usa um valor padrão **apenas para desenvolvimento**.
crie sua conta em `POST /api/auth/register` e um evento em `POST /api/events`.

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
| POST | `/api/auth/forgot-password` | público | Envia link de redefinição de senha (sempre 204) |
| POST | `/api/auth/reset-password` | público | Troca a senha com o token do link (204) |
| GET | `/api/events` | público | Lista eventos (`?city=` `?name=`) |
| GET | `/api/events/{id}` | público | Detalhe do evento |
| POST | `/api/events` | JWT | Cria evento |
| GET | `/api/listings` | público | Lista anúncios ativos (`?eventId=`) |
| GET | `/api/listings/{id}` | público | Detalhe do anúncio |
| GET | `/api/listings/me` | JWT | Meus anúncios |
| POST | `/api/listings` | JWT | Publica ingresso para revenda |
| PATCH | `/api/listings/{id}/sold` | JWT (dono) | Marca como vendido |
| DELETE | `/api/listings/{id}` | JWT (dono) | Cancela anúncio |

Envie o token em `Authorization: Bearer <token>`.

## Estrutura

```
com.revende.backend
├── config       SecurityConfig
├── controller   Auth/Event/Listing controllers
├── dto          records de request/response
├── model        User, Event, TicketListing, enums
├── repository   Spring Data JPA
├── security     JwtService, JwtAuthFilter, UserDetailsService
├── service      regras de negócio
└── exception    NotFoundException, GlobalExceptionHandler
```

## PostgreSQL (opcional)

No `application.yml`, comente o bloco H2 e descomente o bloco PostgreSQL.

## Próximos passos sugeridos

- Entidade `Order`/`Purchase` para concretizar a compra
- Pagamento (Pix / cartão)
- Upload de imagem do evento
- Avaliações de vendedor
- Paginação e filtros avançados (data, categoria, faixa de preço)
