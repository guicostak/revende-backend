package com.revende.backend.catalog.application.port;

/**
 * Critério da busca de eventos. Os dois filtros se somam: cidade exata, sem diferença de
 * caixa, e `busca`, um trecho do nome, do local ou da cidade, sem diferença de caixa nem de
 * acento. Nulo ou em branco é "sem filtro".
 */
public record EventFilter(String city, String busca) {

    public EventFilter {
        city = blankToNull(city);
        busca = blankToNull(busca);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
