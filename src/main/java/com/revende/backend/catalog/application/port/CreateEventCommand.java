package com.revende.backend.catalog.application.port;

import java.time.Instant;

public record CreateEventCommand(
        Long requesterId,
        String name,
        String description,
        Instant startsAt,
        String venue,
        String city,
        String categoriaSlug,
        String parceiroSlug,
        String imageUrl) {}
