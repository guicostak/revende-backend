---
tags: [adr, convencao, linguagem-ubiqua]
status: aceita
data: 2026-12-22
---

# ADR-0006 — Domínio em português

**Status:** Aceita · **Data:** 2026-12-22 · Vale para este repositório e para o `revende-frontend`

## Contexto

O código seguia "tudo em inglês", e o domínio pagava o preço da tradução. O anúncio virou
`TicketListing`, um nome que ninguém do negócio usa e que, para quem não conhece o jargão
de marketplace, se lê como "lista". A conversa diz *anúncio*, a tela diz *anúncio*, as
regras dizem *anúncio* — e o código dizia outra coisa.

A linguagem ubíqua do DDD (Evans; Fowler, *UbiquitousLanguage*) pede o contrário: a palavra
do negócio é a palavra do código. E boa parte do nosso domínio não tem tradução honesta:
CPF, Pix, meia-entrada, Decreto dos Fãs.

## Decisão

**Domínio em português; mecanismo em inglês.**

| Em português | Em inglês |
|---|---|
| Entidades, objetos de valor, enums de negócio e seus valores | Sufixo de papel técnico: `Controller`, `Service`, `Repository`, `Port`, `UseCase`, `Request`, `Response` |
| Tabelas e colunas | Infraestrutura sem domínio: `SecurityConfig`, `JwtAuthenticationFilter`, `PageQuery` |
| Casos de uso e métodos de negócio (`publicar`, `cancelarPor`) | Métodos herdados do framework: `findById`, `save` |
| Exceções de domínio, campos e rotas da API | Primitivos de UI sem domínio no front: `Button`, `Field` |

O nome junta os dois: termo do domínio + papel técnico — `Anuncio`, `AnuncioController`,
`PublicarAnuncioService`, `CategoriaJpaRepository`.

Identificadores **sem acento nem cedilha** (`Anuncio`, `Preco`, `ordem_exibicao`): o Java
aceita, mas ferramenta, terminal e busca não tratam igual. Termo sem tradução fica como o
negócio diz: `cpf`, `chavePix`, `MEIA`.

## Migração

- Código novo já nasce em português. O primeiro é [[Categoria]].
- **Não há renomeação em massa.** O que existe em inglês fica como está; um agregado só é
  renomeado quando for remodelado por outro motivo, e aí inteiro de uma vez: entidade,
  tabela, colunas, rota, DTO e os tipos do front juntos. Metade renomeada é pior que nenhuma.
- Rota renomeada convive com a antiga até o front trocar (CLAUDE.md §8). Tabela renomeada
  segue os três passos de migração (§3.5).

## Consequências

**Positivas:** conversa, regra, tela e código com a mesma palavra; nenhum nome de jargão
para explicar; termos brasileiros sem tradução forçada.

**Negativas:** o código mistura idiomas na fronteira domínio/mecanismo
(`PublicarAnuncioService`); a migração dos nomes atuais é trabalho real e passa pelo banco.

**Mitigação:** a fronteira é uma regra só (a tabela acima), e a migração anda junto com a
remodelagem, que já ia mexer nesses agregados.

## Alternativas descartadas

- **Tudo em inglês com nomes melhores** (`Listing`, `Offer`) — continua exigindo tradução
  mental, e `listing` se lê como "lista".
- **Tudo em português, inclusive o mecanismo** (`ControladorDeAnuncio`) — briga com o
  framework e com toda a documentação dele, sem ganho de entendimento.

Ver [[Glossário]] · [[Índice de Decisões]]
