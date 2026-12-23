package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.entity.TipoDeIngresso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoDeIngressoJpaRepository extends JpaRepository<TipoDeIngresso, Long> {

    List<TipoDeIngresso> findByEventIdOrderByOrdemAscNomeAsc(Long eventId);
}
