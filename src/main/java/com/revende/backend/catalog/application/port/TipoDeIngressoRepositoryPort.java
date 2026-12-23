package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.TipoDeIngresso;
import java.util.List;

public interface TipoDeIngressoRepositoryPort {

    /** Os tipos do evento, na ordem em que ele os apresenta. */
    List<TipoDeIngresso> buscarDoEvento(Long eventId);

    List<TipoDeIngresso> salvarTodos(List<TipoDeIngresso> tipos);
}
