package com.revende.backend.marketplace.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.revende.backend.marketplace.model.ListingNotActiveException;
import com.revende.backend.marketplace.model.ListingStatus;
import com.revende.backend.marketplace.model.NotListingOwnerException;
import com.revende.backend.marketplace.model.TicketType;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TicketListingTest {

    private static final Long SELLER = 7L;
    private static final Long STRANGER = 8L;
    private static final Instant PUBLISHED_AT = Instant.parse("2026-12-01T12:00:00Z");
    private static final Instant LATER = PUBLISHED_AT.plusSeconds(3600);

    private TicketListing publish() {
        return TicketListing.publish(
                1L,
                SELLER,
                TicketType.INTEIRA,
                new BigDecimal("200.00"),
                new BigDecimal("150.00"),
                2,
                null,
                PUBLISHED_AT);
    }

    @Test
    void shouldBeActiveWhenPublished() {
        TicketListing listing = publish();

        assertThat(listing.getStatus()).isEqualTo(ListingStatus.ATIVO);
        assertThat(listing.getCreatedAt()).isEqualTo(PUBLISHED_AT);
        assertThat(listing.getUpdatedAt()).isEqualTo(PUBLISHED_AT);
    }

    @Test
    void shouldMarkSoldWhenRequesterIsSeller() {
        TicketListing listing = publish();

        listing.markSoldBy(SELLER, LATER);

        assertThat(listing.getStatus()).isEqualTo(ListingStatus.VENDIDO);
        assertThat(listing.getUpdatedAt()).isEqualTo(LATER);
    }

    @Test
    void shouldCancelWithoutDeletingWhenRequesterIsSeller() {
        TicketListing listing = publish();

        listing.cancelBy(SELLER, LATER);

        assertThat(listing.getStatus()).isEqualTo(ListingStatus.CANCELADO);
    }

    @Test
    void shouldRejectChangeWhenRequesterIsNotSellerAndKeepTheListingUntouched() {
        TicketListing listing = publish();

        assertThatThrownBy(() -> listing.markSoldBy(STRANGER, LATER)).isInstanceOf(NotListingOwnerException.class);
        assertThatThrownBy(() -> listing.cancelBy(STRANGER, LATER)).isInstanceOf(NotListingOwnerException.class);
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.ATIVO);
        assertThat(listing.getUpdatedAt()).isEqualTo(PUBLISHED_AT);
    }

    @Test
    void shouldCheckOwnershipBeforeStateSoStrangersLearnNothing() {
        TicketListing listing = publish();
        listing.markSoldBy(SELLER, LATER);

        assertThatThrownBy(() -> listing.cancelBy(STRANGER, LATER)).isInstanceOf(NotListingOwnerException.class);
    }

    @Test
    void shouldRejectAnyTransitionOutOfSold() {
        TicketListing listing = publish();
        listing.markSoldBy(SELLER, LATER);

        assertThatThrownBy(() -> listing.markSoldBy(SELLER, LATER))
                .isInstanceOf(ListingNotActiveException.class)
                .hasMessageContaining("vendido");
        // Cancelar depois de vendido apagaria o registro da venda — o furo da v1.
        assertThatThrownBy(() -> listing.cancelBy(SELLER, LATER)).isInstanceOf(ListingNotActiveException.class);
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.VENDIDO);
    }

    @Test
    void shouldRejectAnyTransitionOutOfCancelled() {
        TicketListing listing = publish();
        listing.cancelBy(SELLER, LATER);

        assertThatThrownBy(() -> listing.markSoldBy(SELLER, LATER))
                .isInstanceOf(ListingNotActiveException.class)
                .hasMessageContaining("cancelado");
        assertThatThrownBy(() -> listing.cancelBy(SELLER, LATER)).isInstanceOf(ListingNotActiveException.class);
    }
}
