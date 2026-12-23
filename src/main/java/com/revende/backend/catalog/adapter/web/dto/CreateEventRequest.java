package com.revende.backend.catalog.adapter.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public record CreateEventRequest(
        @NotBlank(message = "Informe o nome do evento.") @Size(max = 160, message = "Use até 160 caracteres.")
                String name,
        @Size(max = 2000, message = "Use até 2000 caracteres.") String description,
        @NotNull(message = "Informe a data do evento.") @Future(message = "A data do evento precisa ser futura.")
                Instant date,
        @NotBlank(message = "Informe o local.") @Size(max = 160, message = "Use até 160 caracteres.") String venue,
        @NotBlank(message = "Informe a cidade.") @Size(max = 100, message = "Use até 100 caracteres.") String city,
        @NotBlank(message = "Escolha a categoria.") @Size(max = 40, message = "Escolha uma categoria da lista.")
                String categoria,
        @NotBlank(message = "Escolha a plataforma do ingresso.")
                @Size(max = 40, message = "Escolha uma plataforma da lista.")
                String parceiro,
        @Size(max = 500, message = "Use até 500 caracteres.")
                @Pattern(regexp = "^(https://.+)?$", message = "A imagem precisa ser um endereço https.")
                String imageUrl,
        /** Sem a lista, o evento nasce com Inteira e Meia-entrada. */
        @Size(min = 1, max = 20, message = "Informe de 1 a 20 tipos de ingresso.")
                List<@Valid @NotNull TipoDeIngressoRequest> tiposDeIngresso) {}
