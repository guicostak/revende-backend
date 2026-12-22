package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Parceiro;
import java.util.List;
import java.util.Map;

public interface ConsultarParceirosUseCase {

    /** Os parceiros que se pode escolher ao criar um evento, em ordem alfabética. */
    List<Parceiro> listarDisponiveisParaRevenda();

    /**
     * Todos os parceiros, inclusive suspensos, pelo id. Serve para montar a resposta de uma
     * lista de eventos com uma consulta só, em vez de uma por evento.
     */
    Map<Long, Parceiro> buscarTodosPorId();
}
