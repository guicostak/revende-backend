package com.revende.backend.identity.application;

import java.time.Duration;
import lombok.Getter;

/** Senhas erradas demais para o mesmo e-mail, do mesmo lugar, em pouco tempo. */
@Getter
public class TooManyLoginAttemptsException extends RuntimeException {

    private final Duration retryAfter;

    public TooManyLoginAttemptsException(Duration retryAfter) {
        super(mensagem(retryAfter));
        this.retryAfter = retryAfter;
    }

    private static String mensagem(Duration espera) {
        long minutos = Math.max(1, (espera.toSeconds() + 59) / 60);
        return "Muitas tentativas de entrar. Espere " + minutos + (minutos == 1 ? " minuto" : " minutos")
                + " e tente de novo, ou redefina a senha.";
    }
}
