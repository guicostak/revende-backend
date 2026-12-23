package com.revende.backend.catalog.application.service;

import com.revende.backend.catalog.application.CategoriaNaoEncontradaException;
import com.revende.backend.catalog.application.ParceiroNaoEncontradoException;
import com.revende.backend.catalog.application.TiposDeIngressoRepetidosException;
import com.revende.backend.catalog.application.port.CategoriaRepositoryPort;
import com.revende.backend.catalog.application.port.CreateEventCommand;
import com.revende.backend.catalog.application.port.CreateEventUseCase;
import com.revende.backend.catalog.application.port.EventRepositoryPort;
import com.revende.backend.catalog.application.port.NovoTipoDeIngresso;
import com.revende.backend.catalog.application.port.ParceiroRepositoryPort;
import com.revende.backend.catalog.application.port.TipoDeIngressoRepositoryPort;
import com.revende.backend.catalog.entity.Categoria;
import com.revende.backend.catalog.entity.Event;
import com.revende.backend.catalog.entity.Parceiro;
import com.revende.backend.catalog.entity.TipoDeIngresso;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
    private final TipoDeIngressoRepositoryPort tiposDeIngresso;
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
        List<NovoTipoDeIngresso> tipos = tiposDoEvento(command.tiposDeIngresso());
        Event event = events.save(Event.builder()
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

        List<TipoDeIngresso> novos = new ArrayList<>();
        for (int i = 0; i < tipos.size(); i++) {
            novos.add(TipoDeIngresso.builder()
                    .eventId(event.getId())
                    .nome(tipos.get(i).nome())
                    .meiaEntrada(tipos.get(i).meiaEntrada())
                    .ordem(i + 1)
                    .build());
        }
        tiposDeIngresso.salvarTodos(novos);
        return event;
    }

    // A lei garante a meia-entrada em evento cultural e esportivo: sem lista, são esses dois.
    private static List<NovoTipoDeIngresso> tiposDoEvento(List<NovoTipoDeIngresso> pedidos) {
        if (pedidos == null || pedidos.isEmpty()) {
            return List.of(
                    new NovoTipoDeIngresso(TipoDeIngresso.INTEIRA, false),
                    new NovoTipoDeIngresso(TipoDeIngresso.MEIA_ENTRADA, true));
        }
        List<NovoTipoDeIngresso> limpos = pedidos.stream()
                .map(tipo -> new NovoTipoDeIngresso(tipo.nome().trim(), tipo.meiaEntrada()))
                .toList();
        long distintos = limpos.stream()
                .map(tipo -> tipo.nome().toLowerCase(Locale.ROOT))
                .distinct()
                .count();
        if (distintos != limpos.size()) {
            throw new TiposDeIngressoRepetidosException();
        }
        return limpos;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
