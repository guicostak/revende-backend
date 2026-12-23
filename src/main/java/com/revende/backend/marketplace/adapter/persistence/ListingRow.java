package com.revende.backend.marketplace.adapter.persistence;

import java.math.BigDecimal;
import java.time.Instant;

/** Linha da consulta de leitura. Os nomes casam com os aliases entre aspas do SQL. */
public interface ListingRow {

    Long getId();

    Long getTipoDeIngressoId();

    String getTipoDeIngressoNome();

    Boolean getTipoDeIngressoMeiaEntrada();

    BigDecimal getOriginalPrice();

    BigDecimal getPrice();

    Integer getQuantity();

    String getDescription();

    String getStatus();

    Instant getCreatedAt();

    Long getEventId();

    String getEventName();

    String getEventDescription();

    Instant getEventStartsAt();

    String getEventVenue();

    String getEventCity();

    String getEventCategory();

    String getEventImageUrl();

    Long getSellerId();

    String getSellerName();

    String getSellerPictureUrl();

    Long getEventOfferCount();
}
