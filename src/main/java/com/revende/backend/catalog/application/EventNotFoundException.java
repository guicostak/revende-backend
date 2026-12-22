package com.revende.backend.catalog.application;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException() {
        super("Evento não encontrado.");
    }
}
