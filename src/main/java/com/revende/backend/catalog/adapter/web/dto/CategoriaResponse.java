package com.revende.backend.catalog.adapter.web.dto;

import com.revende.backend.catalog.entity.Categoria;

/** Sem id: o identificador público é o slug, que é o que vai para a URL do front. */
public record CategoriaResponse(String slug, String nome) {

    public static CategoriaResponse from(Categoria categoria) {
        return new CategoriaResponse(categoria.getSlug(), categoria.getNome());
    }
}
