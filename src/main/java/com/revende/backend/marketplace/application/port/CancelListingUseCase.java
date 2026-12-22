package com.revende.backend.marketplace.application.port;

public interface CancelListingUseCase {

    void cancel(Long listingId, Long requesterId);
}
