package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.application.port.EventFilter;
import com.revende.backend.catalog.application.port.EventRepositoryPort;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventPersistenceAdapter implements EventRepositoryPort {

    private static final String ANY = "";

    private final EventJpaRepository repository;

    @Override
    public Optional<Event> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public PageResult<Event> findStartingAfter(Instant instant, EventFilter filter, PageQuery page) {
        String namePattern = filter.name() == null ? ANY : "%" + filter.name().toLowerCase(Locale.ROOT) + "%";
        Page<Event> result = repository.findUpcoming(
                instant,
                filter.city() == null ? ANY : filter.city(),
                namePattern,
                PageRequest.of(page.page(), page.size()));
        return PageResult.of(result.getContent(), page, result.getTotalElements());
    }

    @Override
    public Event save(Event event) {
        return repository.save(event);
    }
}
