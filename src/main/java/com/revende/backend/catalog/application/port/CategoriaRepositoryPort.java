package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Categoria;
import java.util.List;
import java.util.Optional;

public interface CategoriaRepositoryPort {

    /** Todas as categorias, na ordem de exibição. */
    List<Categoria> buscarTodasEmOrdemDeExibicao();

    Optional<Categoria> buscarPorSlug(String slug);
}
