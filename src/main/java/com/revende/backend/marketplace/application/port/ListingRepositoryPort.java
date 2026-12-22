package com.revende.backend.marketplace.application.port;

import com.revende.backend.marketplace.entity.TicketListing;
import java.util.Optional;

/** Lado de escrita: carrega e grava o agregado. */
public interface ListingRepositoryPort {

    Optional<TicketListing> findById(Long id);

    TicketListing save(TicketListing listing);
}
