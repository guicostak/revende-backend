package com.revende.backend.marketplace.application.port;

import com.revende.backend.marketplace.model.TicketType;
import java.math.BigDecimal;

/** `sellerId` vem do token, nunca do corpo da requisição. */
public record PublishListingCommand(
        Long sellerId,
        Long eventId,
        TicketType ticketType,
        BigDecimal originalPrice,
        BigDecimal price,
        int quantity,
        String description) {}
