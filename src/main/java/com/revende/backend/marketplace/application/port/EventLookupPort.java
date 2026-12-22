package com.revende.backend.marketplace.application.port;

import java.util.Optional;

/** O que o marketplace precisa saber do catálogo para aceitar um anúncio. */
public interface EventLookupPort {

    /** Quando o evento começa e se aceita anúncio, ou vazio se ele não existe. */
    Optional<EventoParaAnunciar> buscarParaAnunciar(Long eventId);
}
