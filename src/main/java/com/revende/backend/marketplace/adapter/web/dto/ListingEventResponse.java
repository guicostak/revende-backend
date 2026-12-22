package com.revende.backend.marketplace.adapter.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.revende.backend.marketplace.application.port.ListingEventView;
import java.time.Instant;

/** Mesmo formato do evento em `/api/events`: o front usa um tipo só para os dois. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListingEventResponse(
        Long id,
        String name,
        String description,
        Instant date,
        String venue,
        String city,
        String category,
        String imageUrl) {

    public static ListingEventResponse from(ListingEventView event) {
        return new ListingEventResponse(
                event.id(),
                event.name(),
                event.description(),
                event.startsAt(),
                event.venue(),
                event.city(),
                event.category(),
                event.imageUrl());
    }
}
