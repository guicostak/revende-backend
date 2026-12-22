package com.revende.backend.marketplace.model;

/** RN-006: só quem vende altera o próprio anúncio. Vira 403. */
public class NotListingOwnerException extends RuntimeException {

    public NotListingOwnerException() {
        super("Só quem publicou o anúncio pode alterá-lo.");
    }
}
