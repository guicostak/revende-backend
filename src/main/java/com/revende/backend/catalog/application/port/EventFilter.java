package com.revende.backend.catalog.application.port;

/**
 * Critério da busca de eventos. Os filtros se somam: cidade exata, sem diferença de caixa;
 * `busca`, um trecho do nome, do local ou da cidade, sem diferença de caixa nem de acento; e
 * `parceiro`, o slug da plataforma que emitiu o ingresso. Nulo ou em branco é "sem filtro".
 */
public record EventFilter(String city, String busca, String parceiro) {

    public EventFilter {
        city = blankToNull(city);
        busca = blankToNull(busca);
        parceiro = blankToNull(parceiro);
    }

    public EventFilter(String city, String busca) {
        this(city, busca, null);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
