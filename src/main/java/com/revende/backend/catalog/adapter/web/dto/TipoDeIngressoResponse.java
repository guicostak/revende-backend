package com.revende.backend.catalog.adapter.web.dto;

import com.revende.backend.catalog.entity.TipoDeIngresso;

/** @param meiaEntrada quem usa precisa comprovar o direito na entrada — o anúncio avisa quem compra */
public record TipoDeIngressoResponse(Long id, String nome, boolean meiaEntrada) {

    public static TipoDeIngressoResponse from(TipoDeIngresso tipo) {
        return new TipoDeIngressoResponse(tipo.getId(), tipo.getNome(), tipo.isMeiaEntrada());
    }
}
