package com.revende.backend.catalog.application;

/** Dois tipos com o mesmo nome no mesmo evento: quem anuncia não saberia qual escolher. */
public class TiposDeIngressoRepetidosException extends RuntimeException {

    public TiposDeIngressoRepetidosException() {
        super("Cada tipo de ingresso precisa de um nome diferente.");
    }
}
