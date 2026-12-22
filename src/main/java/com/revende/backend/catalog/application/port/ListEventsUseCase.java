package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Event;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;

public interface ListEventsUseCase {

    /** Eventos que ainda não começaram, do mais próximo para o mais distante. */
    PageResult<Event> listUpcoming(EventFilter filter, PageQuery page);
}
