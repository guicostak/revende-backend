package com.revende.backend.marketplace.application.port;

import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Lado de leitura: o anúncio já com evento e vendedor, numa consulta só por página.
 * É o que impede o N+1 que a vitrine da v1 tinha.
 */
public interface ListingQueryPort {

    PageResult<ListingView> findActive(ListingFilter filter, Instant eventsAfter, PageQuery page);

    Optional<ListingView> findViewById(Long id);

    PageResult<ListingView> findBySeller(Long sellerId, PageQuery page);

    List<String> findActiveCities(Instant eventsAfter);
}
