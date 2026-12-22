package com.revende.backend.catalog.application.service;

import com.revende.backend.catalog.application.EventNotFoundException;
import com.revende.backend.catalog.application.port.EventRepositoryPort;
import com.revende.backend.catalog.application.port.GetEventUseCase;
import com.revende.backend.catalog.entity.Event;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetEventService implements GetEventUseCase {

    private final EventRepositoryPort events;

    @Override
    @Transactional(readOnly = true)
    public Event get(Long id) {
        return events.findById(id).orElseThrow(EventNotFoundException::new);
    }
}
