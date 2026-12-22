package com.revende.backend.marketplace.application.service;

import com.revende.backend.marketplace.application.ListingNotFoundException;
import com.revende.backend.marketplace.application.port.CancelListingUseCase;
import com.revende.backend.marketplace.application.port.ListingRepositoryPort;
import com.revende.backend.marketplace.entity.TicketListing;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancelListingService implements CancelListingUseCase {

    private final ListingRepositoryPort listings;
    private final Clock clock;

    @Override
    @Transactional
    public void cancel(Long listingId, Long requesterId) {
        TicketListing listing = listings.findById(listingId).orElseThrow(ListingNotFoundException::new);
        listing.cancelBy(requesterId, clock.instant());
        listings.save(listing);
    }
}
