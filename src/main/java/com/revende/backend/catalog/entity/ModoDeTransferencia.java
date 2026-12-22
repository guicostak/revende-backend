package com.revende.backend.catalog.entity;

/** Como o ingresso troca de titular na plataforma que o emitiu. */
public enum ModoDeTransferencia {
    /** Quem vende troca o titular no app da plataforma, e o comprador confirma. */
    NA_PLATAFORMA,
    /** A Revende chama a plataforma, que invalida o código antigo e emite outro. */
    API,
    /** A plataforma não permite troca de titular: não há revenda. */
    NAO_PERMITE
}
