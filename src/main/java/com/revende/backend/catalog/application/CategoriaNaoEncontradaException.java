package com.revende.backend.catalog.application;

/** Slug que não está na lista curada: erro de quem preencheu, não recurso ausente. */
public class CategoriaNaoEncontradaException extends RuntimeException {

    public CategoriaNaoEncontradaException() {
        super("Escolha uma categoria da lista.");
    }
}
