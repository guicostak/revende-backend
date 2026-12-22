package com.revende.backend.marketplace.model;

/** RN-007: vendido e cancelado são terminais. Vira 409. */
public class ListingNotActiveException extends RuntimeException {

    public ListingNotActiveException(ListingStatus current) {
        super(
                current == ListingStatus.VENDIDO
                        ? "Este anúncio já foi marcado como vendido."
                        : "Este anúncio já foi cancelado.");
    }
}
