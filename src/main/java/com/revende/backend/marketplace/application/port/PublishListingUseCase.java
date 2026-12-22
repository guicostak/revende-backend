package com.revende.backend.marketplace.application.port;

public interface PublishListingUseCase {

    ListingView publish(PublishListingCommand command);
}
