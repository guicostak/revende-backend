package com.revende.backend.identity.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @param rememberMe "manter conectado". Ausente vale desmarcado, que é o padrão da tela.
 */
public record LoginRequest(
        @NotBlank(message = "Informe o e-mail.") String email,
        @NotBlank(message = "Informe a senha.") String password,
        Boolean rememberMe) {

    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", password=***, rememberMe=" + rememberMe + "]";
    }
}
