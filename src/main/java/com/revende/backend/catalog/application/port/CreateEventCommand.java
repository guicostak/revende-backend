package com.revende.backend.catalog.application.port;

import java.time.Instant;
import java.util.List;

public record CreateEventCommand(
        Long requesterId,
        String name,
        String description,
        Instant startsAt,
        String venue,
        String city,
        String categoriaSlug,
        String parceiroSlug,
        String imageUrl,
        /** Nulo: o evento nasce com Inteira e Meia-entrada. */
        List<NovoTipoDeIngresso> tiposDeIngresso) {}
