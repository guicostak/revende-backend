package com.revende.backend.catalog.application.port;

/** Ordem da lista de eventos. Ver RN-016 para o que conta como relevante. */
public enum OrdemDosEventos {
    /** Do mais próximo para o mais distante: a agenda. */
    DATA,
    /** Quem tem mais gente vendendo, com peso maior para o que acontece logo. */
    RELEVANCIA
}
