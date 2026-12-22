package com.revende.backend.marketplace.adapter.catalog;

import com.revende.backend.catalog.application.EventNotFoundException;
import com.revende.backend.catalog.application.port.ConsultarParceirosUseCase;
import com.revende.backend.catalog.application.port.GetEventUseCase;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.marketplace.application.port.EventLookupPort;
import com.revende.backend.marketplace.application.port.EventoParaAnunciar;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Ponte para o catálogo: o marketplace pergunta pelo port de entrada dele, nunca pela tabela. */
@Component
@RequiredArgsConstructor
public class CatalogEventLookupAdapter implements EventLookupPort {

    private final GetEventUseCase getEvent;
    private final ConsultarParceirosUseCase parceiros;

    @Override
    public Optional<EventoParaAnunciar> buscarParaAnunciar(Long eventId) {
        Event event;
        try {
            event = getEvent.get(eventId);
        } catch (EventNotFoundException exception) {
            return Optional.empty();
        }
        var parceiro = event.getParceiroId() == null
                ? null
                : parceiros.buscarTodosPorId().get(event.getParceiroId());
        return Optional.of(new EventoParaAnunciar(event.getStartsAt(), event.aceitaAnuncio(parceiro)));
    }
}
