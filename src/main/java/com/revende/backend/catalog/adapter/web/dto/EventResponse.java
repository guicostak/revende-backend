package com.revende.backend.catalog.adapter.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.catalog.entity.Parceiro;
import java.time.Instant;

/** `date` mantém o nome do contrato que o front já consome. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EventResponse(
        Long id,
        String name,
        String description,
        Instant date,
        String venue,
        String city,
        String category,
        String imageUrl,
        ParceiroResponse parceiro,
        boolean aceitaAnuncio) {

    /**
     * @param parceiro o parceiro do evento, ou nulo se ele não tem. {@code aceitaAnuncio} vai
     *     para o formulário de anunciar explicar o motivo antes do envio, não depois.
     */
    public static EventResponse from(Event event, Parceiro parceiro) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getStartsAt(),
                event.getVenue(),
                event.getCity(),
                event.getCategory(),
                event.getImageUrl(),
                parceiro == null ? null : ParceiroResponse.from(parceiro),
                event.aceitaAnuncio(parceiro));
    }
}
