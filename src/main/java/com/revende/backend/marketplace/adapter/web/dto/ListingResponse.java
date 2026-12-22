package com.revende.backend.marketplace.adapter.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.marketplace.model.ListingStatus;
import com.revende.backend.marketplace.model.TicketType;
import java.math.BigDecimal;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListingResponse(
        Long id,
        ListingEventResponse event,
        Long sellerId,
        String sellerName,
        String sellerPictureUrl,
        TicketType ticketType,
        BigDecimal originalPrice,
        BigDecimal price,
        int quantity,
        String description,
        ListingStatus status,
        Instant createdAt,
        Integer eventOfferCount) {

    public static ListingResponse from(ListingView view) {
        return new ListingResponse(
                view.id(),
                ListingEventResponse.from(view.event()),
                view.sellerId(),
                view.sellerName(),
                view.sellerPictureUrl(),
                view.ticketType(),
                view.originalPrice(),
                view.price(),
                view.quantity(),
                view.description(),
                view.status(),
                view.createdAt(),
                view.eventOfferCount());
    }
}
