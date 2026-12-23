package com.revende.backend.catalog.application.service;

import com.revende.backend.catalog.application.EventNotFoundException;
import com.revende.backend.catalog.application.port.EventRepositoryPort;
import com.revende.backend.catalog.application.port.ListarTiposDeIngressoUseCase;
import com.revende.backend.catalog.application.port.TipoDeIngressoRepositoryPort;
import com.revende.backend.catalog.entity.TipoDeIngresso;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListarTiposDeIngressoService implements ListarTiposDeIngressoUseCase {

    private final EventRepositoryPort events;
    private final TipoDeIngressoRepositoryPort tipos;

    @Override
    @Transactional(readOnly = true)
    public List<TipoDeIngresso> doEvento(Long eventId) {
        // Lista vazia diria "o evento não vende nada"; evento que não existe é outra resposta.
        if (events.findById(eventId).isEmpty()) {
            throw new EventNotFoundException();
        }
        return tipos.buscarDoEvento(eventId);
    }
}
