package com.revende.backend.marketplace.entity;

import com.revende.backend.marketplace.model.ListingNotActiveException;
import com.revende.backend.marketplace.model.ListingStatus;
import com.revende.backend.marketplace.model.NotListingOwnerException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Anúncio de ingresso. Sem setter: o estado só muda pelos métodos com nome de negócio, que
 * carregam as duas invariantes do agregado — posse (RN-006) e ciclo de vida (RN-007).
 * Evento e vendedor entram por id, não por objeto.
 */
@Entity
@Table(name = "ticket_listings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class TicketListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /** Um dos tipos que o evento vende. O banco confere que é do mesmo evento (V13). */
    @Column(name = "tipo_de_ingresso_id", nullable = false)
    private Long tipoDeIngressoId;

    @Column(name = "original_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer quantity;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ListingStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** RN-005: todo anúncio nasce ativo. */
    @SuppressWarnings("java:S107")
    public static TicketListing publish(
            Long eventId,
            Long sellerId,
            Long tipoDeIngressoId,
            BigDecimal originalPrice,
            BigDecimal price,
            int quantity,
            String description,
            Instant now) {
        return TicketListing.builder()
                .eventId(eventId)
                .sellerId(sellerId)
                .tipoDeIngressoId(tipoDeIngressoId)
                .originalPrice(originalPrice)
                .price(price)
                .quantity(quantity)
                .description(description)
                .status(ListingStatus.ATIVO)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public void markSoldBy(Long requesterId, Instant now) {
        transitionTo(ListingStatus.VENDIDO, requesterId, now);
    }

    /** RN-012: cancelar não apaga, muda a situação. */
    public void cancelBy(Long requesterId, Instant now) {
        transitionTo(ListingStatus.CANCELADO, requesterId, now);
    }

    public boolean isActive() {
        return status == ListingStatus.ATIVO;
    }

    // Posse antes de estado: quem não é dono não descobre em que situação o anúncio está.
    private void transitionTo(ListingStatus target, Long requesterId, Instant now) {
        if (!sellerId.equals(requesterId)) {
            throw new NotListingOwnerException();
        }
        if (!isActive()) {
            throw new ListingNotActiveException(status);
        }
        status = target;
        updatedAt = now;
    }
}
