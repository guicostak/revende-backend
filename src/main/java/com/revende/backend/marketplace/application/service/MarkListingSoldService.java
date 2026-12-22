package com.revende.backend.marketplace.application.service;

import com.revende.backend.marketplace.application.ListingNotFoundException;
import com.revende.backend.marketplace.application.port.ListingQueryPort;
import com.revende.backend.marketplace.application.port.ListingRepositoryPort;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.marketplace.application.port.MarkListingSoldUseCase;
import com.revende.backend.marketplace.entity.TicketListing;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** "Vendido" é declaração de quem vende, sem contraparte (RN-014). */
@Service
@RequiredArgsConstructor
public class MarkListingSoldService implements MarkListingSoldUseCase {

    private final ListingRepositoryPort listings;
    private final ListingQueryPort listingViews;
    private final Clock clock;

    @Override
    @Transactional
    public ListingView markSold(Long listingId, Long requesterId) {
        TicketListing listing = listings.findById(listingId).orElseThrow(ListingNotFoundException::new);
        listing.markSoldBy(requesterId, clock.instant());
        listings.save(listing);
        return ListingViews.require(listingViews, listingId);
    }
}
