package com.revende.backend.catalog.application.port;

/**
 * Critério da busca de eventos. Os dois filtros se somam: cidade exata e trecho do nome,
 * ambos sem diferença de caixa. Nulo ou em branco é "sem filtro".
 */
public record EventFilter(String city, String name) {

    public EventFilter {
        city = blankToNull(city);
        name = blankToNull(name);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
