package com.revende.backend.marketplace.adapter.catalog;

import com.revende.backend.catalog.application.EventNotFoundException;
import com.revende.backend.catalog.application.port.GetEventUseCase;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.marketplace.application.port.EventLookupPort;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Ponte para o catálogo: o marketplace pergunta pelo port de entrada dele, nunca pela tabela. */
@Component
@RequiredArgsConstructor
public class CatalogEventLookupAdapter implements EventLookupPort {

    private final GetEventUseCase getEvent;

    @Override
    public Optional<Instant> findStart(Long eventId) {
        try {
            return Optional.of(getEvent.get(eventId)).map(Event::getStartsAt);
        } catch (EventNotFoundException exception) {
            return Optional.empty();
        }
    }
}
