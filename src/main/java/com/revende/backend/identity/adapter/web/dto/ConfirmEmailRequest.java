package com.revende.backend.identity.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmEmailRequest(@NotBlank @Size(max = 200) String token) {}
