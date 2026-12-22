package com.revende.backend.marketplace.application.port;

/**
 * Critério da vitrine. Os filtros se somam: evento, cidade exata, e um termo livre que
 * procura em nome do evento, cidade e categoria. Nulo ou em branco é "sem filtro".
 * `onePerEvent` deixa só a oferta mais barata de cada evento — a grade da home.
 */
public record ListingFilter(Long eventId, String city, String query, boolean onePerEvent) {

    public ListingFilter {
        city = blankToNull(city);
        query = blankToNull(query);
    }

    public static ListingFilter none() {
        return new ListingFilter(null, null, null, false);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
