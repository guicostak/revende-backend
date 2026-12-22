package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.application.port.ParceiroRepositoryPort;
import com.revende.backend.catalog.entity.Parceiro;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ParceiroPersistenceAdapter implements ParceiroRepositoryPort {

    private final ParceiroJpaRepository repository;

    @Override
    public List<Parceiro> buscarTodos() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Override
    public Optional<Parceiro> buscarPorSlug(String slug) {
        return repository.findBySlug(slug);
    }

    @Override
    public Optional<Parceiro> buscarPorId(Long id) {
        return repository.findById(id);
    }
}
