package com.revende.backend.marketplace.application.port;

import java.time.Instant;
import java.util.Optional;

/** O que o marketplace precisa saber do catálogo para aceitar um anúncio. */
public interface EventLookupPort {

    /** Quando o evento começa, ou vazio se ele não existe. */
    Optional<Instant> findStart(Long eventId);
}
