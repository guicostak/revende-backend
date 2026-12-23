package com.revende.backend.marketplace.application.port;

import java.math.BigDecimal;

/** `sellerId` vem do token, nunca do corpo da requisição. */
public record PublishListingCommand(
        Long sellerId,
        Long eventId,
        Long tipoDeIngressoId,
        BigDecimal originalPrice,
        BigDecimal price,
        int quantity,
        String description) {}
