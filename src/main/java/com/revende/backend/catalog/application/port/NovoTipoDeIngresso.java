package com.revende.backend.catalog.application.port;

/** Um tipo de ingresso no cadastro do evento, antes de ter id. */
public record NovoTipoDeIngresso(String nome, boolean meiaEntrada) {}
