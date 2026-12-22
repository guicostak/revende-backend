package com.revende.backend.catalog.adapter.web;

import com.revende.backend.catalog.adapter.web.dto.CreateEventRequest;
import com.revende.backend.catalog.adapter.web.dto.EventResponse;
import com.revende.backend.catalog.application.port.ConsultarParceirosUseCase;
import com.revende.backend.catalog.application.port.CreateEventCommand;
import com.revende.backend.catalog.application.port.CreateEventUseCase;
import com.revende.backend.catalog.application.port.EventFilter;
import com.revende.backend.catalog.application.port.GetEventUseCase;
import com.revende.backend.catalog.application.port.ListEventsUseCase;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.catalog.entity.Parceiro;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import com.revende.backend.shared.security.AuthenticatedPrincipal;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final ListEventsUseCase listEvents;
    private final GetEventUseCase getEvent;
    private final CreateEventUseCase createEvent;
    private final ConsultarParceirosUseCase parceiros;

    @GetMapping
    public PageResult<EventResponse> list(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return listEvents
                .listUpcoming(new EventFilter(city, name), PageQuery.of(page, size))
                .map(comParceiro(parceiros.buscarTodosPorId()));
    }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id) {
        return comParceiro(parceiros.buscarTodosPorId()).apply(getEvent.get(id));
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(
            @AuthenticationPrincipal AuthenticatedPrincipal principal, @Valid @RequestBody CreateEventRequest request) {
        Event created = createEvent.create(new CreateEventCommand(
                principal.userId(),
                request.name(),
                request.description(),
                request.date(),
                request.venue(),
                request.city(),
                request.categoria(),
                request.parceiro(),
                request.imageUrl()));
        return ResponseEntity.created(URI.create("/api/events/" + created.getId()))
                .body(comParceiro(parceiros.buscarTodosPorId()).apply(created));
    }

    // Os parceiros são poucos e vêm numa consulta só: nada de uma por evento da página.
    private static Function<Event, EventResponse> comParceiro(Map<Long, Parceiro> parceirosPorId) {
        return event -> EventResponse.from(
                event, event.getParceiroId() == null ? null : parceirosPorId.get(event.getParceiroId()));
    }
}
