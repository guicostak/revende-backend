package com.revende.backend.catalog.application.port;

import com.revende.backend.catalog.entity.Event;

public interface CreateEventUseCase {

    Event create(CreateEventCommand command);
}
