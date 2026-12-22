package com.revende.backend.marketplace.application.service;

import com.revende.backend.marketplace.application.ListingNotFoundException;
import com.revende.backend.marketplace.application.port.ListingQueryPort;
import com.revende.backend.marketplace.application.port.ListingView;

/** Relê o anúncio recém-gravado no formato de exibição, para a resposta da escrita. */
final class ListingViews {

    private ListingViews() {}

    static ListingView require(ListingQueryPort views, Long listingId) {
        return views.findViewById(listingId).orElseThrow(ListingNotFoundException::new);
    }
}
