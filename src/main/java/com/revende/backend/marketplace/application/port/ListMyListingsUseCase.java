package com.revende.backend.marketplace.application.port;

import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;

public interface ListMyListingsUseCase {

    /** Todos os anúncios de quem vende, em qualquer situação, do mais recente ao mais antigo. */
    PageResult<ListingView> listMine(Long sellerId, PageQuery page);
}
