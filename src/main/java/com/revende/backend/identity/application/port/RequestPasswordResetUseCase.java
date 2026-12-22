package com.revende.backend.identity.application.port;

public interface RequestPasswordResetUseCase {

    void requestReset(String email);
}
