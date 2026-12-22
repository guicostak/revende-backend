package com.revende.backend.marketplace.application.port;

import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;

public interface ListActiveListingsUseCase {

    /** RN-008: só anúncio ativo, e só de evento que ainda não começou. */
    PageResult<ListingView> listActive(ListingFilter filter, PageQuery page);
}
