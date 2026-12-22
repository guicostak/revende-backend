package com.revende.backend.marketplace.application.port;

import java.time.Instant;

/** O que a vitrine mostra do evento: cópia de leitura, não o agregado do catálogo. */
public record ListingEventView(
        Long id,
        String name,
        String description,
        Instant startsAt,
        String venue,
        String city,
        String category,
        String imageUrl) {}
