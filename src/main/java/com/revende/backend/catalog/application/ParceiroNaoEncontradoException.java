package com.revende.backend.catalog.application;

/** Plataforma fora da lista, suspensa ou que não permite troca: erro de quem preencheu. */
public class ParceiroNaoEncontradoException extends RuntimeException {

    public ParceiroNaoEncontradoException() {
        super("Escolha uma plataforma da lista.");
    }
}
