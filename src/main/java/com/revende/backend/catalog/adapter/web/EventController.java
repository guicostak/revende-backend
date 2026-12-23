package com.revende.backend.catalog.adapter.web;

import com.revende.backend.catalog.adapter.web.dto.CreateEventRequest;
import com.revende.backend.catalog.adapter.web.dto.EventResponse;
import com.revende.backend.catalog.adapter.web.dto.TipoDeIngressoResponse;
import com.revende.backend.catalog.application.port.ConsultarParceirosUseCase;
import com.revende.backend.catalog.application.port.CreateEventCommand;
import com.revende.backend.catalog.application.port.CreateEventUseCase;
import com.revende.backend.catalog.application.port.EventFilter;
import com.revende.backend.catalog.application.port.GetEventUseCase;
import com.revende.backend.catalog.application.port.ListEventsUseCase;
import com.revende.backend.catalog.application.port.ListarTiposDeIngressoUseCase;
import com.revende.backend.catalog.application.port.NovoTipoDeIngresso;
import com.revende.backend.catalog.application.port.OrdemDosEventos;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.catalog.entity.Parceiro;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import com.revende.backend.shared.security.AuthenticatedPrincipal;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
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
    private final ListarTiposDeIngressoUseCase tiposDeIngresso;

    /**
     * @param q trecho do nome, do local ou da cidade, sem diferença de acento nem de caixa
     * @param ordem {@code data} (padrão) ou {@code relevancia}, que é a RN-016
     * @param parceiro slug da plataforma que emitiu o ingresso: o {@code /anunciar} escolhe a
     *     plataforma antes do evento
     */
    @GetMapping
    public PageResult<EventResponse> list(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) OrdemDosEventos ordem,
            @RequestParam(required = false) String parceiro,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return listEvents
                .listUpcoming(
                        new EventFilter(city, q, parceiro),
                        ordem == null ? OrdemDosEventos.DATA : ordem,
                        PageQuery.of(page, size))
                .map(comParceiro(parceiros.buscarTodosPorId()));
    }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id) {
        return comParceiro(parceiros.buscarTodosPorId()).apply(getEvent.get(id));
    }

    /** Os tipos de ingresso que o evento vende, na ordem dele. Quem anuncia escolhe daqui. */
    @GetMapping("/{id}/tipos-de-ingresso")
    public List<TipoDeIngressoResponse> tiposDeIngresso(@PathVariable Long id) {
        return tiposDeIngresso.doEvento(id).stream()
                .map(TipoDeIngressoResponse::from)
                .toList();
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
                request.imageUrl(),
                request.tiposDeIngresso() == null
                        ? null
                        : request.tiposDeIngresso().stream()
                                .map(tipo -> new NovoTipoDeIngresso(tipo.nome(), tipo.meiaEntrada()))
                                .toList()));
        return ResponseEntity.created(URI.create("/api/events/" + created.getId()))
                .body(comParceiro(parceiros.buscarTodosPorId()).apply(created));
    }

    // Os parceiros são poucos e vêm numa consulta só: nada de uma por evento da página.
    private static Function<Event, EventResponse> comParceiro(Map<Long, Parceiro> parceirosPorId) {
        return event -> EventResponse.from(
                event, event.getParceiroId() == null ? null : parceirosPorId.get(event.getParceiroId()));
    }
}
