package com.revende.backend.marketplace.application.port;

public interface MarkListingSoldUseCase {

    ListingView markSold(Long listingId, Long requesterId);
}
