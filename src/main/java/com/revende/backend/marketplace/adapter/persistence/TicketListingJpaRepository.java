package com.revende.backend.marketplace.adapter.persistence;

import com.revende.backend.marketplace.entity.TicketListing;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Escrita pelo agregado; leitura por SQL nativo que junta evento e vendedor numa consulta
 * só (ADR-0004). Filtro vazio é valor-sentinela — 0 e '' —, não nulo: o Postgres não
 * infere o tipo de um parâmetro nulo comparado com nada.
 */
public interface TicketListingJpaRepository extends JpaRepository<TicketListing, Long> {

    String VIEW_COLUMNS =
            """
            l.id AS "id", t.id AS "tipoDeIngressoId", t.nome AS "tipoDeIngressoNome",
                   t.meia_entrada AS "tipoDeIngressoMeiaEntrada", l.original_price AS "originalPrice",
                   l.price AS "price", l.quantity AS "quantity", l.description AS "description",
                   l.status AS "status", l.created_at AS "createdAt",
                   e.id AS "eventId", e.name AS "eventName", e.description AS "eventDescription",
                   e.starts_at AS "eventStartsAt", e.venue AS "eventVenue", e.city AS "eventCity",
                   e.category AS "eventCategory", e.image_url AS "eventImageUrl",
                   u.id AS "sellerId", u.name AS "sellerName", u.profile_picture_url AS "sellerPictureUrl"
            """;

    // Fora da vitrine a contagem de ofertas do evento não se aplica: vai nula.
    String SELECT_VIEW = "SELECT " + VIEW_COLUMNS + ", CAST(NULL AS BIGINT) AS \"eventOfferCount\" ";

    String FROM_JOINED =
            """
            FROM ticket_listings l
            JOIN events e ON e.id = l.event_id
            JOIN users u ON u.id = l.seller_id
            JOIN tipos_de_ingresso t ON t.id = l.tipo_de_ingresso_id
            """;

    String WHERE_ACTIVE =
            """
            WHERE l.status = 'ATIVO'
              AND e.starts_at > :after
              AND (:eventId = 0 OR l.event_id = :eventId)
              AND (:city = '' OR lower(e.city) = lower(:city))
              AND (:categoria = '' OR e.categoria_id = (SELECT c.id FROM categorias c WHERE c.slug = :categoria))
              AND (:term = '' OR lower(e.name) LIKE :term OR lower(e.city) LIKE :term
                   OR lower(coalesce(e.category, '')) LIKE :term)
            """;

    // Cada anúncio leva quantas ofertas ativas o evento tem, e a posição dele entre elas por
    // preço. Com `onePerEvent`, só a primeira — a mais barata — de cada evento fica.
    String RANKED_ACTIVE = "SELECT "
            + VIEW_COLUMNS
            + """
            , COUNT(*) OVER (PARTITION BY l.event_id) AS "eventOfferCount",
              ROW_NUMBER() OVER (PARTITION BY l.event_id ORDER BY l.price, l.id) AS "offerRank"
            """
            + FROM_JOINED
            + WHERE_ACTIVE;

    String KEEP_RANKED = ") ranked WHERE (:onePerEvent = FALSE OR ranked.\"offerRank\" = 1) ";

    @Query(
            value = "SELECT * FROM (" + RANKED_ACTIVE + KEEP_RANKED
                    + "ORDER BY ranked.\"eventStartsAt\", ranked.\"price\", ranked.\"id\"",
            countQuery = "SELECT count(*) FROM (" + RANKED_ACTIVE + KEEP_RANKED,
            nativeQuery = true)
    Page<ListingRow> findActive(
            @Param("after") Instant after,
            @Param("eventId") long eventId,
            @Param("city") String city,
            @Param("term") String term,
            @Param("categoria") String categoria,
            @Param("onePerEvent") boolean onePerEvent,
            Pageable pageable);

    @Query(value = SELECT_VIEW + FROM_JOINED + "WHERE l.id = :id", nativeQuery = true)
    Optional<ListingRow> findViewById(@Param("id") Long id);

    @Query(
            value = SELECT_VIEW + FROM_JOINED + "WHERE l.seller_id = :sellerId ORDER BY l.created_at DESC, l.id DESC",
            countQuery = "SELECT count(*) FROM ticket_listings l WHERE l.seller_id = :sellerId",
            nativeQuery = true)
    Page<ListingRow> findBySeller(@Param("sellerId") Long sellerId, Pageable pageable);

    @Query(
            value =
                    """
                    SELECT DISTINCT e.city
                    FROM ticket_listings l JOIN events e ON e.id = l.event_id
                    WHERE l.status = 'ATIVO' AND e.starts_at > :after
                    ORDER BY e.city
                    """,
            nativeQuery = true)
    List<String> findActiveCities(@Param("after") Instant after);
}
