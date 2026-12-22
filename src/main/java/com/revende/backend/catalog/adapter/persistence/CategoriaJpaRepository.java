package com.revende.backend.catalog.adapter.persistence;

import com.revende.backend.catalog.entity.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaJpaRepository extends JpaRepository<Categoria, Long> {

    // O id desempata: ordem determinística mesmo se duas categorias dividirem a posição.
    List<Categoria> findAllByOrderByOrdemExibicaoAscIdAsc();

    Optional<Categoria> findBySlug(String slug);
}
