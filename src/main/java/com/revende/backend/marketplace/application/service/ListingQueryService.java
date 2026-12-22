package com.revende.backend.marketplace.application.service;

import com.revende.backend.marketplace.application.ListingNotFoundException;
import com.revende.backend.marketplace.application.port.GetListingUseCase;
import com.revende.backend.marketplace.application.port.ListActiveListingsUseCase;
import com.revende.backend.marketplace.application.port.ListListingCitiesUseCase;
import com.revende.backend.marketplace.application.port.ListMyListingsUseCase;
import com.revende.backend.marketplace.application.port.ListingFilter;
import com.revende.backend.marketplace.application.port.ListingQueryPort;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * As quatro leituras do marketplace. Ficam juntas porque nenhuma orquestra nada: cada uma
 * delega a uma consulta. A regra de leitura que existe — vitrine só com evento futuro —
 * mora aqui, e não na consulta, para o "agora" vir do relógio injetado.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListingQueryService
        implements ListActiveListingsUseCase, GetListingUseCase, ListMyListingsUseCase, ListListingCitiesUseCase {

    private final ListingQueryPort listings;
    private final Clock clock;

    @Override
    public PageResult<ListingView> listActive(ListingFilter filter, PageQuery page) {
        return listings.findActive(filter, clock.instant(), page);
    }

    @Override
    public ListingView get(Long id) {
        return listings.findViewById(id).orElseThrow(ListingNotFoundException::new);
    }

    @Override
    public PageResult<ListingView> listMine(Long sellerId, PageQuery page) {
        return listings.findBySeller(sellerId, page);
    }

    @Override
    public List<String> listCities() {
        return listings.findActiveCities(clock.instant());
    }
}
