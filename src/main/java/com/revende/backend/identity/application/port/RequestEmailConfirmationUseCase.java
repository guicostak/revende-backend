package com.revende.backend.identity.application.port;

/** Manda um link novo de confirmação. Conta já confirmada não recebe nada. */
public interface RequestEmailConfirmationUseCase {

    void requestNew(Long userId);
}
