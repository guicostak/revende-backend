package com.revende.backend.marketplace.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revende.backend.marketplace.application.ListingNotFoundException;
import com.revende.backend.marketplace.application.port.ListingQueryPort;
import com.revende.backend.marketplace.application.port.ListingRepositoryPort;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.marketplace.entity.TicketListing;
import com.revende.backend.marketplace.model.ListingStatus;
import com.revende.backend.marketplace.model.NotListingOwnerException;
import com.revende.backend.marketplace.model.TicketType;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Vender e cancelar: o service só carrega, delega ao agregado e grava. */
@ExtendWith(MockitoExtension.class)
class ListingTransitionServicesTest {

    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Mock
    private ListingRepositoryPort listings;

    @Mock
    private ListingQueryPort views;

    private TicketListing listing;

    @BeforeEach
    void setUp() {
        listing = TicketListing.publish(
                1L, 7L, TicketType.INTEIRA, BigDecimal.TEN, BigDecimal.ONE, 1, null, NOW.minusSeconds(60));
    }

    @Test
    void shouldMarkSoldAndAnswerWithTheFreshView() {
        when(listings.findById(5L)).thenReturn(Optional.of(listing));
        ListingView view = mock(ListingView.class);
        when(views.findViewById(5L)).thenReturn(Optional.of(view));

        ListingView result = new MarkListingSoldService(listings, views, CLOCK).markSold(5L, 7L);

        assertThat(result).isSameAs(view);
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.VENDIDO);
        verify(listings).save(listing);
    }

    @Test
    void shouldCancel() {
        when(listings.findById(5L)).thenReturn(Optional.of(listing));

        new CancelListingService(listings, CLOCK).cancel(5L, 7L);

        assertThat(listing.getStatus()).isEqualTo(ListingStatus.CANCELADO);
        verify(listings).save(listing);
    }

    @Test
    void shouldNotSaveWhenRequesterIsNotSeller() {
        when(listings.findById(5L)).thenReturn(Optional.of(listing));

        assertThatThrownBy(() -> new CancelListingService(listings, CLOCK).cancel(5L, 8L))
                .isInstanceOf(NotListingOwnerException.class);
        verify(listings, never()).save(any());
    }

    @Test
    void shouldAnswerNotFoundForUnknownListing() {
        when(listings.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new MarkListingSoldService(listings, views, CLOCK).markSold(5L, 7L))
                .isInstanceOf(ListingNotFoundException.class);
        assertThatThrownBy(() -> new CancelListingService(listings, CLOCK).cancel(5L, 7L))
                .isInstanceOf(ListingNotFoundException.class);
    }
}
