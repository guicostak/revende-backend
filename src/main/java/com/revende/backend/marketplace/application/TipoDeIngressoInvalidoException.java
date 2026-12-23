package com.revende.backend.marketplace.application;

/** O tipo escolhido não é um dos que o evento vende: erro de quem preencheu. */
public class TipoDeIngressoInvalidoException extends RuntimeException {

    public TipoDeIngressoInvalidoException() {
        super("Escolha um dos tipos de ingresso deste evento.");
    }
}
