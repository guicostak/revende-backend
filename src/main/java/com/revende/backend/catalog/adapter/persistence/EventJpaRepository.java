package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

/** A busca do catálogo, com filtros que variam, fica em {@link EventSearch}. */
public interface EventJpaRepository extends JpaRepository<Event, Long> {}
