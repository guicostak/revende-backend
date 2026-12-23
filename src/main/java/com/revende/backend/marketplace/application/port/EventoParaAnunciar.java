package com.revende.backend.marketplace.application.port;

import java.time.Instant;
import java.util.Set;

/**
 * @param aceitaAnuncio falso quando o evento não tem parceiro que aceite revenda, ou quando o
 *     organizador proíbe a troca de titular — ver [[Parceiros e transferência do ingresso]]
 * @param tiposDeIngresso os ids dos tipos de ingresso que o evento vende
 */
public record EventoParaAnunciar(Instant inicio, boolean aceitaAnuncio, Set<Long> tiposDeIngresso) {

    public EventoParaAnunciar {
        tiposDeIngresso = Set.copyOf(tiposDeIngresso);
    }

    public boolean vende(Long tipoDeIngressoId) {
        return tipoDeIngressoId != null && tiposDeIngresso.contains(tipoDeIngressoId);
    }
}
