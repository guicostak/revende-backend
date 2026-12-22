package com.revende.backend.catalog.application.service;

import com.revende.backend.catalog.application.CategoriaNaoEncontradaException;
import com.revende.backend.catalog.application.ParceiroNaoEncontradoException;
import com.revende.backend.catalog.application.port.CategoriaRepositoryPort;
import com.revende.backend.catalog.application.port.CreateEventCommand;
import com.revende.backend.catalog.application.port.CreateEventUseCase;
import com.revende.backend.catalog.application.port.EventRepositoryPort;
import com.revende.backend.catalog.application.port.ParceiroRepositoryPort;
import com.revende.backend.catalog.entity.Categoria;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.catalog.entity.Parceiro;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Qualquer conta cadastra evento enquanto RN-010 não define quem cura o catálogo. */
@Service
@RequiredArgsConstructor
public class CreateEventService implements CreateEventUseCase {

    private final EventRepositoryPort events;
    private final CategoriaRepositoryPort categorias;
    private final ParceiroRepositoryPort parceiros;
    private final Clock clock;

    @Override
    @Transactional
    public Event create(CreateEventCommand command) {
        Categoria categoria = categorias
                .buscarPorSlug(command.categoriaSlug().trim())
                .orElseThrow(CategoriaNaoEncontradaException::new);
        // Sem parceiro que aceite revenda, o evento não serviria para anunciar.
        Parceiro parceiro = parceiros
                .buscarPorSlug(command.parceiroSlug().trim())
                .filter(Parceiro::aceitaRevenda)
                .orElseThrow(ParceiroNaoEncontradoException::new);
        return events.save(Event.builder()
                .name(command.name().trim())
                .description(blankToNull(command.description()))
                .startsAt(command.startsAt())
                .venue(command.venue().trim())
                .city(command.city().trim())
                .category(categoria.getNome())
                .categoriaId(categoria.getId())
                .parceiroId(parceiro.getId())
                .imageUrl(blankToNull(command.imageUrl()))
                .createdBy(command.requesterId())
                .createdAt(clock.instant())
                .build());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
