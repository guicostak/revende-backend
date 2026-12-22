package com.revende.backend.marketplace.application.port;

import com.revende.backend.marketplace.model.ListingStatus;
import com.revende.backend.marketplace.model.TicketType;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Anúncio pronto para exibir: com o evento e o nome público de quem vende. Nunca e-mail,
 * telefone ou qualquer outro dado de contato.
 */
public record ListingView(
        Long id,
        ListingEventView event,
        Long sellerId,
        String sellerName,
        /** Foto pública de quem vende; nula quando a pessoa não cadastrou uma. */
        String sellerPictureUrl,
        TicketType ticketType,
        BigDecimal originalPrice,
        BigDecimal price,
        int quantity,
        String description,
        ListingStatus status,
        Instant createdAt,
        /** Ofertas ativas do mesmo evento na vitrine, contando esta. Nulo fora da vitrine. */
        Integer eventOfferCount) {}
