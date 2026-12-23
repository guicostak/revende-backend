package com.revende.backend.marketplace.adapter.persistence;

import com.revende.backend.marketplace.application.port.ListingEventView;
import com.revende.backend.marketplace.application.port.ListingFilter;
import com.revende.backend.marketplace.application.port.ListingQueryPort;
import com.revende.backend.marketplace.application.port.ListingRepositoryPort;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.marketplace.application.port.TipoDeIngressoDoAnuncio;
import com.revende.backend.marketplace.entity.TicketListing;
import com.revende.backend.marketplace.model.ListingStatus;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ListingPersistenceAdapter implements ListingRepositoryPort, ListingQueryPort {

    private static final long ANY_EVENT = 0L;
    private static final String ANY_TEXT = "";

    private final TicketListingJpaRepository repository;

    @Override
    public Optional<TicketListing> findById(Long id) {
        return repository.findById(id);
    }

    // Flush imediato: a resposta da escrita relê o anúncio por SQL nativo, na mesma transação.
    @Override
    public TicketListing save(TicketListing listing) {
        return repository.saveAndFlush(listing);
    }

    @Override
    public PageResult<ListingView> findActive(ListingFilter filter, Instant eventsAfter, PageQuery page) {
        String term = filter.query() == null ? ANY_TEXT : "%" + filter.query().toLowerCase(Locale.ROOT) + "%";
        Page<ListingRow> rows = repository.findActive(
                eventsAfter,
                filter.eventId() == null ? ANY_EVENT : filter.eventId(),
                filter.city() == null ? ANY_TEXT : filter.city(),
                term,
                filter.categoria() == null ? ANY_TEXT : filter.categoria(),
                filter.onePerEvent(),
                PageRequest.of(page.page(), page.size()));
        return toPage(rows, page);
    }

    @Override
    public Optional<ListingView> findViewById(Long id) {
        return repository.findViewById(id).map(this::toView);
    }

    @Override
    public PageResult<ListingView> findBySeller(Long sellerId, PageQuery page) {
        return toPage(repository.findBySeller(sellerId, PageRequest.of(page.page(), page.size())), page);
    }

    @Override
    public List<String> findActiveCities(Instant eventsAfter) {
        return repository.findActiveCities(eventsAfter);
    }

    private PageResult<ListingView> toPage(Page<ListingRow> rows, PageQuery page) {
        return PageResult.of(rows.getContent().stream().map(this::toView).toList(), page, rows.getTotalElements());
    }

    private ListingView toView(ListingRow row) {
        ListingEventView event = new ListingEventView(
                row.getEventId(),
                row.getEventName(),
                row.getEventDescription(),
                row.getEventStartsAt(),
                row.getEventVenue(),
                row.getEventCity(),
                row.getEventCategory(),
                row.getEventImageUrl());
        return new ListingView(
                row.getId(),
                event,
                row.getSellerId(),
                row.getSellerName(),
                row.getSellerPictureUrl(),
                new TipoDeIngressoDoAnuncio(
                        row.getTipoDeIngressoId(),
                        row.getTipoDeIngressoNome(),
                        Boolean.TRUE.equals(row.getTipoDeIngressoMeiaEntrada())),
                row.getOriginalPrice(),
                row.getPrice(),
                row.getQuantity(),
                row.getDescription(),
                ListingStatus.valueOf(row.getStatus()),
                row.getCreatedAt(),
                row.getEventOfferCount() == null
                        ? null
                        : row.getEventOfferCount().intValue());
    }
}
