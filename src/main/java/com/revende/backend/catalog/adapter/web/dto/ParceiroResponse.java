package com.revende.backend.catalog.adapter.web.dto;

import com.revende.backend.catalog.entity.Parceiro;

/** Sem id: o identificador público é o slug, como na categoria. */
public record ParceiroResponse(String slug, String nome) {

    public static ParceiroResponse from(Parceiro parceiro) {
        return new ParceiroResponse(parceiro.getSlug(), parceiro.getNome());
    }
}
