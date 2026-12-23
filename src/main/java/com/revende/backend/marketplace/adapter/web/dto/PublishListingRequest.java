package com.revende.backend.marketplace.adapter.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Sem `sellerId`: quem vende é sempre o dono do token. */
public record PublishListingRequest(
        @NotNull(message = "Escolha o evento.") @Positive(message = "Evento inválido.") Long eventId,
        @NotNull(message = "Escolha o tipo de ingresso.") @Positive(message = "Tipo de ingresso inválido.")
                Long tipoDeIngressoId,
        @NotNull(message = "Informe o preço original.")
                @Positive(message = "O preço original precisa ser maior que zero.")
                @Digits(integer = 8, fraction = 2, message = "Use no máximo duas casas decimais.")
                BigDecimal originalPrice,
        @NotNull(message = "Informe o preço de venda.")
                @Positive(message = "O preço de venda precisa ser maior que zero.")
                @Digits(integer = 8, fraction = 2, message = "Use no máximo duas casas decimais.")
                BigDecimal price,
        @NotNull(message = "Informe a quantidade.")
                @Min(value = 1, message = "Anuncie pelo menos um ingresso.")
                @Max(value = 20, message = "Anuncie até 20 ingressos por vez.")
                Integer quantity,
        @Size(max = 1000, message = "Use até 1000 caracteres.") String description) {}
