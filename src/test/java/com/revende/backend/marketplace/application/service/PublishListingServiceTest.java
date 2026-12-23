package com.revende.backend.marketplace.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revende.backend.marketplace.application.EventAlreadyStartedException;
import com.revende.backend.marketplace.application.EventoSemRevendaException;
import com.revende.backend.marketplace.application.ListingEventNotFoundException;
import com.revende.backend.marketplace.application.TipoDeIngressoInvalidoException;
import com.revende.backend.marketplace.application.port.EventLookupPort;
import com.revende.backend.marketplace.application.port.EventoParaAnunciar;
import com.revende.backend.marketplace.application.port.ListingQueryPort;
import com.revende.backend.marketplace.application.port.ListingRepositoryPort;
import com.revende.backend.marketplace.application.port.ListingView;
import com.revende.backend.marketplace.application.port.PublishListingCommand;
import com.revende.backend.marketplace.entity.TicketListing;
import com.revende.backend.marketplace.model.ListingStatus;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PublishListingServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final PublishListingCommand COMMAND =
            new PublishListingCommand(7L, 3L, 11L, new BigDecimal("100.00"), new BigDecimal("80.00"), 2, "  ");

    @Mock
    private EventLookupPort events;

    @Mock
    private ListingRepositoryPort listings;

    @Mock
    private ListingQueryPort views;

    private PublishListingService service;

    @BeforeEach
    void setUp() {
        service = new PublishListingService(events, listings, views, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldPublishActiveListingForTheSellerFromTheToken() {
        when(events.buscarParaAnunciar(3L))
                .thenReturn(Optional.of(new EventoParaAnunciar(NOW.plusSeconds(86_400), true, Set.of(11L, 12L))));
        TicketListing saved = mock(TicketListing.class);
        when(saved.getId()).thenReturn(42L);
        when(listings.save(any())).thenReturn(saved);
        ListingView view = mock(ListingView.class);
        when(views.findViewById(42L)).thenReturn(Optional.of(view));

        assertThat(service.publish(COMMAND)).isSameAs(view);

        ArgumentCaptor<TicketListing> captor = ArgumentCaptor.forClass(TicketListing.class);
        verify(listings).save(captor.capture());
        TicketListing published = captor.getValue();
        assertThat(published.getSellerId()).isEqualTo(7L);
        assertThat(published.getEventId()).isEqualTo(3L);
        assertThat(published.getTipoDeIngressoId()).isEqualTo(11L);
        assertThat(published.getStatus()).isEqualTo(ListingStatus.ATIVO);
        assertThat(published.getDescription()).isNull();
        assertThat(published.getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldRejectWhenEventDoesNotExist() {
        when(events.buscarParaAnunciar(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.publish(COMMAND)).isInstanceOf(ListingEventNotFoundException.class);
        verify(listings, never()).save(any());
    }

    @Test
    void shouldRejectWhenEventAlreadyStarted() {
        when(events.buscarParaAnunciar(3L)).thenReturn(Optional.of(new EventoParaAnunciar(NOW, true, Set.of(11L))));

        assertThatThrownBy(() -> service.publish(COMMAND)).isInstanceOf(EventAlreadyStartedException.class);
        verify(listings, never()).save(any());
    }

    @Test
    void shouldRejectWhenTheEventHasNoPlatformThatAcceptsResale() {
        when(events.buscarParaAnunciar(3L))
                .thenReturn(Optional.of(new EventoParaAnunciar(NOW.plusSeconds(86_400), false, Set.of(11L))));

        assertThatThrownBy(() -> service.publish(COMMAND)).isInstanceOf(EventoSemRevendaException.class);
        verify(listings, never()).save(any());
    }

    @Test
    void shouldRejectATicketTypeThatTheEventDoesNotSell() {
        when(events.buscarParaAnunciar(3L))
                .thenReturn(Optional.of(new EventoParaAnunciar(NOW.plusSeconds(86_400), true, Set.of(12L, 13L))));

        assertThatThrownBy(() -> service.publish(COMMAND)).isInstanceOf(TipoDeIngressoInvalidoException.class);
        verify(listings, never()).save(any());
    }
}
