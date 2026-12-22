package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Parceiro;
import java.util.List;
import java.util.Optional;

public interface ParceiroRepositoryPort {

    /** Todos os parceiros, em ordem alfabética. A lista é curta: entra por migração. */
    List<Parceiro> buscarTodos();

    Optional<Parceiro> buscarPorSlug(String slug);

    Optional<Parceiro> buscarPorId(Long id);
}
