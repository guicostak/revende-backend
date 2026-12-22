package com.revende.backend.identity.application;

import java.time.Duration;
import lombok.Getter;

/**
 * Senhas erradas demais para o mesmo e-mail, do mesmo lugar, em pouco tempo.
 *
 * A mensagem não diz quanto falta: quem está adivinhando a senha não precisa de
 * cronômetro, e quem esqueceu a senha só precisa saber que é para tentar depois. O tempo
 * vai no `Retry-After`, para cliente automático.
 */
@Getter
public class TooManyLoginAttemptsException extends RuntimeException {

    public static final String MENSAGEM = "Muitas tentativas de entrar. Tente novamente mais tarde.";

    private final Duration retryAfter;

    public TooManyLoginAttemptsException(Duration retryAfter) {
        super(MENSAGEM);
        this.retryAfter = retryAfter;
    }
}
