package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.application.port.TipoDeIngressoRepositoryPort;
import com.revende.backend.catalog.entity.TipoDeIngresso;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TipoDeIngressoPersistenceAdapter implements TipoDeIngressoRepositoryPort {

    private final TipoDeIngressoJpaRepository repository;

    @Override
    public List<TipoDeIngresso> buscarDoEvento(Long eventId) {
        return repository.findByEventIdOrderByOrdemAscNomeAsc(eventId);
    }

    @Override
    public List<TipoDeIngresso> salvarTodos(List<TipoDeIngresso> tipos) {
        return repository.saveAll(tipos);
    }
}
