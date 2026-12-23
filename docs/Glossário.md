---
tags: [dominio, glossario]
---

# Glossário

Vocabulário único do projeto. Estes termos devem aparecer **iguais** na conversa com
o negócio, nas notas deste vault e nos nomes de classe do código.

> [!important] Desde a [[ADR-0006 Domínio em português]], o código usa o termo em português.
> A coluna "Inglês (código)" registra o nome que ainda existe e sai quando o agregado for
> migrado. Termo novo entra só em português.

| Português (negócio) | Inglês (código) | Significado |
|---|---|---|
| Usuário | `User` | Pessoa com conta. Pode vender e navegar. Ver [[Usuário]] |
| Vendedor | `Seller` | Papel do usuário que publica um anúncio. Não é entidade separada |
| Comprador | `Buyer` | Quem procura ingresso. **Ainda não existe no sistema** — ver [[RN-014 Plataforma não intermedia pagamento]] |
| Evento | `Event` | Show, festival ou jogo com data, local e cidade. Ver [[Evento]] |
| Anúncio | `TicketListing` | Oferta de revenda de um lote de ingressos. Ver [[Anúncio de Ingresso]] |
| Lote | `quantity` | Quantidade de ingressos de um anúncio, vendida em bloco. Ver [[RN-009 Lote de ingressos é indivisível]] |
| Preço original | `originalPrice` | Quanto o vendedor pagou na compra oficial |
| Preço de revenda | `price` | Quanto o vendedor pede. Ver [[RN-004 Preço de revenda é livre]] |
| Tipo de ingresso | `TipoDeIngresso` | Um dos ingressos que o evento vende ("Pista", "Camarote", "Meia-entrada"); lista de cada evento. Ver [[Tipo de Ingresso]] |
| Situação do anúncio | `ListingStatus` | Ativo, vendido ou cancelado. Ver [[Status do Anúncio]] |
| Categoria | `Categoria` | Tipo de evento para navegar: Shows, Festivais, Teatro... Lista curada. Ver [[Categoria]] |
| Parceiro | `Parceiro` | Plataforma que emitiu o ingresso original (Sympla, Eventim...). Todo evento tem um; é onde o ingresso troca de titular. Na tela, "emitido pela Sympla", nunca "parceira". Ver [[Parceiros e transferência do ingresso]] |
| Vitrine | — | Conjunto de anúncios ativos visíveis sem login. Ver [[RN-008 Vitrine mostra apenas anúncios ativos]] |

> [!warning] Termos proibidos
> **"Ticket"** e **"listing"** não entram no domínio: o primeiro confunde ingresso com
> anúncio, o segundo se lê como "lista". A oferta é **Anúncio** (`Anuncio`); o ingresso
> individual, quando virar entidade, é **Ingresso** (`Ingresso`). `TicketListing` é nome
> legado e sai na migração do agregado ([[ADR-0006 Domínio em português]]).
> **"Deletar anúncio"** também: a operação é *cancelar* — ver [[RN-012 Cancelamento é lógico]].
