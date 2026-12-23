package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.application.port.EventFilter;
import com.revende.backend.catalog.application.port.EventRepositoryPort;
import com.revende.backend.catalog.application.port.OrdemDosEventos;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventPersistenceAdapter implements EventRepositoryPort {

    private final EventJpaRepository repository;
    private final EventSearch search;

    @Override
    public Optional<Event> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public PageResult<Event> findStartingAfter(
            Instant instant, EventFilter filter, OrdemDosEventos ordem, PageQuery page) {
        List<Event> events = search.page(instant, filter, ordem, page.page(), page.size());
        // Página incompleta já diz o total: a contagem só vai ao banco quando precisa.
        long total = events.size() < page.size() && (page.page() == 0 || !events.isEmpty())
                ? (long) page.page() * page.size() + events.size()
                : search.count(instant, filter);
        return PageResult.of(events, page, total);
    }

    @Override
    public Event save(Event event) {
        return repository.save(event);
    }
}
