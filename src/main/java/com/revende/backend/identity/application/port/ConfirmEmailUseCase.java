package com.revende.backend.identity.application.port;

/** Confirma o e-mail pelo link. Não exige login: o link pode ser aberto em outro aparelho. */
public interface ConfirmEmailUseCase {

    void confirm(String rawToken);
}
