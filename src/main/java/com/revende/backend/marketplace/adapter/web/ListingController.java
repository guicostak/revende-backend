package com.revende.backend.marketplace.adapter.web;

import com.revende.backend.marketplace.adapter.web.dto.ListingResponse;
import com.revende.backend.marketplace.adapter.web.dto.PublishListingRequest;
import com.revende.backend.marketplace.application.port.CancelListingUseCase;
import com.revende.backend.marketplace.application.port.GetListingUseCase;
import com.revende.backend.marketplace.application.port.ListActiveListingsUseCase;
import com.revende.backend.marketplace.application.port.ListListingCitiesUseCase;
import com.revende.backend.marketplace.application.port.ListMyListingsUseCase;
import com.revende.backend.marketplace.application.port.ListingFilter;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.marketplace.application.port.MarkListingSoldUseCase;
import com.revende.backend.marketplace.application.port.PublishListingCommand;
import com.revende.backend.marketplace.application.port.PublishListingUseCase;
import com.revende.backend.shared.pagination.PageQuery;
import com.revende.backend.shared.pagination.PageResult;
import com.revende.backend.shared.security.AuthenticatedPrincipal;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListActiveListingsUseCase listActive;
    private final GetListingUseCase getListing;
    private final ListMyListingsUseCase listMine;
    private final ListListingCitiesUseCase listCities;
    private final PublishListingUseCase publishListing;
    private final MarkListingSoldUseCase markSold;
    private final CancelListingUseCase cancelListing;

    @GetMapping
    public PageResult<ListingResponse> list(
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String categoria,
            @RequestParam(defaultValue = "false") boolean onePerEvent,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return listActive
                .listActive(new ListingFilter(eventId, city, q, categoria, onePerEvent), PageQuery.of(page, size))
                .map(ListingResponse::from);
    }

    @GetMapping("/cities")
    public List<String> cities() {
        return listCities.listCities();
    }

    @GetMapping("/me")
    public PageResult<ListingResponse> mine(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return listMine.listMine(principal.userId(), PageQuery.of(page, size)).map(ListingResponse::from);
    }

    @GetMapping("/{id}")
    public ListingResponse get(@PathVariable Long id) {
        return ListingResponse.from(getListing.get(id));
    }

    @PostMapping
    public ResponseEntity<ListingResponse> publish(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            @Valid @RequestBody PublishListingRequest request) {
        ListingView published = publishListing.publish(new PublishListingCommand(
                principal.userId(),
                request.eventId(),
                request.tipoDeIngressoId(),
                request.originalPrice(),
                request.price(),
                request.quantity(),
                request.description()));
        return ResponseEntity.created(URI.create("/api/listings/" + published.id()))
                .body(ListingResponse.from(published));
    }

    @PatchMapping("/{id}/sold")
    public ListingResponse markSold(@AuthenticationPrincipal AuthenticatedPrincipal principal, @PathVariable Long id) {
        return ListingResponse.from(markSold.markSold(id, principal.userId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(
            @AuthenticationPrincipal AuthenticatedPrincipal principal, @PathVariable Long id) {
        cancelListing.cancel(id, principal.userId());
        return ResponseEntity.noContent().build();
    }
}
