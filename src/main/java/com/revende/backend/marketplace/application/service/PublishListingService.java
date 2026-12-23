package com.revende.backend.marketplace.application.service;

import com.revende.backend.marketplace.application.EventAlreadyStartedException;
import com.revende.backend.marketplace.application.EventoSemRevendaException;
import com.revende.backend.marketplace.application.ListingEventNotFoundException;
import com.revende.backend.marketplace.application.TipoDeIngressoInvalidoException;
import com.revende.backend.marketplace.application.port.EventLookupPort;
import com.revende.backend.marketplace.application.port.EventoParaAnunciar;
import com.revende.backend.marketplace.application.port.ListingQueryPort;
import com.revende.backend.marketplace.application.port.ListingRepositoryPort;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.marketplace.application.port.PublishListingCommand;
import com.revende.backend.marketplace.application.port.PublishListingUseCase;
import com.revende.backend.marketplace.entity.TicketListing;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PublishListingService implements PublishListingUseCase {

    private final EventLookupPort events;
    private final ListingRepositoryPort listings;
    private final ListingQueryPort listingViews;
    private final Clock clock;

    @Override
    @Transactional
    public ListingView publish(PublishListingCommand command) {
        Instant now = clock.instant();
        EventoParaAnunciar evento =
                events.buscarParaAnunciar(command.eventId()).orElseThrow(ListingEventNotFoundException::new);
        if (!evento.inicio().isAfter(now)) {
            throw new EventAlreadyStartedException();
        }
        if (!evento.aceitaAnuncio()) {
            throw new EventoSemRevendaException();
        }
        if (!evento.vende(command.tipoDeIngressoId())) {
            throw new TipoDeIngressoInvalidoException();
        }

        TicketListing saved = listings.save(TicketListing.publish(
                command.eventId(),
                command.sellerId(),
                command.tipoDeIngressoId(),
                command.originalPrice(),
                command.price(),
                command.quantity(),
                blankToNull(command.description()),
                now));

        return ListingViews.require(listingViews, saved.getId());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
