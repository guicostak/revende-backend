package com.revende.backend.marketplace.application;

/** RN-011: anúncio exige evento existente. */
public class ListingEventNotFoundException extends RuntimeException {

    public ListingEventNotFoundException() {
        super("Evento não encontrado.");
    }
}
