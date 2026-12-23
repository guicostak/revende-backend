package com.revende.backend.catalog.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoDeIngressoRequest(
        @NotBlank(message = "Informe o nome do tipo de ingresso.") @Size(max = 80, message = "Use até 80 caracteres.")
                String nome,
        boolean meiaEntrada) {}
