package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Event;

public interface GetEventUseCase {

    /** Qualquer evento, inclusive passado: link compartilhado não pode morrer. */
    Event get(Long id);
}
