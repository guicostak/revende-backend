package com.revende.backend.marketplace.application.port;

public interface GetListingUseCase {

    /** Em qualquer situação, com a situação visível: link compartilhado não morre. */
    ListingView get(Long id);
}
