package com.revende.backend.catalog.adapter.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.revende.backend.catalog.entity.Parceiro;

/**
 * Sem id: o identificador público é o slug, como na categoria. `logoUrl` não vai quando a
 * plataforma não tem logo.
 */
public record ParceiroResponse(String slug, String nome, @JsonInclude(JsonInclude.Include.NON_NULL) String logoUrl) {

    public static ParceiroResponse from(Parceiro parceiro) {
        return new ParceiroResponse(parceiro.getSlug(), parceiro.getNome(), parceiro.getLogoUrl());
    }
}
