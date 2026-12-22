package com.revende.backend.marketplace.application;

/** Ingresso de evento que já começou não se vende mais. Vira 409. */
public class EventAlreadyStartedException extends RuntimeException {

    public EventAlreadyStartedException() {
        super("Este evento já começou. Não é mais possível anunciar ingresso para ele.");
    }
}
