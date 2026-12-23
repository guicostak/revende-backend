package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.TipoDeIngresso;
import java.util.List;

public interface ListarTiposDeIngressoUseCase {

    /**
     * Os tipos de ingresso que o evento vende, na ordem dele.
     *
     * @throws com.revende.backend.catalog.application.EventNotFoundException se o evento não existe
     */
    List<TipoDeIngresso> doEvento(Long eventId);
}
