package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.entity.Parceiro;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParceiroJpaRepository extends JpaRepository<Parceiro, Long> {

    List<Parceiro> findAllByOrderByNomeAsc();

    Optional<Parceiro> findBySlug(String slug);
}
