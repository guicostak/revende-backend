package com.revende.backend.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(nullable = false, length = 160)
    private String venue;

    @Column(nullable = false, length = 100)
    private String city;

    /** Nome da categoria, mantido enquanto a vitrine lê dele. A fonte é `categoriaId`. */
    @Column(length = 60)
    private String category;

    @Column(name = "categoria_id")
    private Long categoriaId;

    /** A plataforma que emitiu o ingresso. Nulo só em evento criado antes da V11. */
    @Column(name = "parceiro_id")
    private Long parceiroId;

    /** Nulo = segue o parceiro. {@code false} quando o organizador proíbe a troca de titular. */
    @Column(name = "transferencia_permitida")
    private Boolean transferenciaPermitida;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /**
     * Sem parceiro que aceite revenda, ou com o organizador proibindo a troca, o ingresso não
     * tem onde trocar de titular — e a garantia do pagamento não tem como conferir a entrega.
     *
     * @param parceiro o parceiro de {@link #getParceiroId()}, ou nulo se o evento não tem
     */
    public boolean aceitaAnuncio(Parceiro parceiro) {
        return parceiro != null
                && parceiro.getId().equals(parceiroId)
                && parceiro.aceitaRevenda()
                && !Boolean.FALSE.equals(transferenciaPermitida);
    }

    public boolean hasStartedAt(Instant instant) {
        return !startsAt.isAfter(instant);
    }
}
