package com.revende.backend.marketplace.application;

/**
 * Evento sem plataforma que permita a troca de titular: a garantia do pagamento não teria
 * como conferir a entrega. Vira 409, como o evento que já começou.
 */
public class EventoSemRevendaException extends RuntimeException {

    public EventoSemRevendaException() {
        super("Este evento não aceita anúncio: a plataforma do ingresso não está disponível para revenda.");
    }
}
