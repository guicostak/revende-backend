package com.revende.backend.identity.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "O link de redefinição está incompleto.") String token,
        @NotBlank(message = "Informe a nova senha.")
                @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.")
                String password) {

    @Override
    public String toString() {
        return "ResetPasswordRequest[token=***, password=***]";
    }
}
