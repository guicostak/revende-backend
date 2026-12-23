package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Event;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import java.time.Instant;
import java.util.Optional;

public interface EventRepositoryPort {

    Optional<Event> findById(Long id);

    PageResult<Event> findStartingAfter(Instant instant, EventFilter filter, OrdemDosEventos ordem, PageQuery page);

    Event save(Event event);
}
