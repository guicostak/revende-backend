package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.application.port.CategoriaRepositoryPort;
import com.revende.backend.catalog.entity.Categoria;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoriaPersistenceAdapter implements CategoriaRepositoryPort {

    private final CategoriaJpaRepository repository;

    @Override
    public List<Categoria> buscarTodasEmOrdemDeExibicao() {
        return repository.findAllByOrderByOrdemExibicaoAscIdAsc();
    }

    @Override
    public Optional<Categoria> buscarPorSlug(String slug) {
        return repository.findBySlug(slug);
    }
}
