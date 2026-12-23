package com.revende.backend.catalog.application.service;

import com.revende.backend.catalog.application.port.EventFilter;
import com.revende.backend.catalog.application.port.EventRepositoryPort;
import com.revende.backend.catalog.application.port.ListEventsUseCase;
import com.revende.backend.catalog.application.port.OrdemDosEventos;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListEventsService implements ListEventsUseCase {

    private final EventRepositoryPort events;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Event> listUpcoming(EventFilter filter, OrdemDosEventos ordem, PageQuery page) {
        return events.findStartingAfter(clock.instant(), filter, ordem, page);
    }
}
