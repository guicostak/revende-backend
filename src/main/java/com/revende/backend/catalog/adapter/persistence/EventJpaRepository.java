package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.entity.Event;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventJpaRepository extends JpaRepository<Event, Long> {

    // Filtro vazio é '' e não nulo: o Hibernate manda nulo como bytea, e o Postgres recusa
    // `lower(bytea)`. `name` chega em minúsculas e com os curingas.
    @Query(
            """
            SELECT e FROM Event e
            WHERE e.startsAt > :after
              AND (:city = '' OR lower(e.city) = lower(:city))
              AND (:name = '' OR lower(e.name) LIKE :name)
            ORDER BY e.startsAt, e.id
            """)
    Page<Event> findUpcoming(
            @Param("after") Instant after,
            @Param("city") String city,
            @Param("name") String namePattern,
            Pageable pageable);
}
