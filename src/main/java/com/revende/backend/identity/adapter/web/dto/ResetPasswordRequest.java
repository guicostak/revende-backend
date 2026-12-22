package com.revende.backend.identity.adapter.web.dto;

import com.revende.backend.shared.validation.MaxUtf8Bytes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "O link de redefinição está incompleto.") String token,
        @NotBlank(message = "Informe a nova senha.")
                @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.")
                @MaxUtf8Bytes(
                        value = 72,
                        message =
                                "A senha ficou longa demais: acentos e emojis ocupam mais espaço. Use uma mais curta.")
                String password) {

    @Override
    public String toString() {
        return "ResetPasswordRequest[token=***, password=***]";
    }
}
