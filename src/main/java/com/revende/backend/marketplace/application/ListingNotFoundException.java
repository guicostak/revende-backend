package com.revende.backend.marketplace.application;

public class ListingNotFoundException extends RuntimeException {

    public ListingNotFoundException() {
        super("Anúncio não encontrado.");
    }
}
