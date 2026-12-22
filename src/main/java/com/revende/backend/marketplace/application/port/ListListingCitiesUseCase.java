package com.revende.backend.marketplace.application.port;

import java.util.List;

public interface ListListingCitiesUseCase {

    /** Cidades com ao menos um anúncio na vitrine, em ordem alfabética. */
    List<String> listCities();
}
