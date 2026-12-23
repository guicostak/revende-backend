package com.revende.backend.identity.application;

import java.time.Duration;
import lombok.Getter;

@Getter
public class EmailConfirmationCooldownException extends RuntimeException {

    private final Duration retryAfter;

    public EmailConfirmationCooldownException(Duration retryAfter) {
        super("Acabamos de enviar um e-mail. Espere um minuto para pedir outro.");
        this.retryAfter = retryAfter;
    }
}
