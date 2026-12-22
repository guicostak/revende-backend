package com.revende.backend.identity.application.port;

/** Encerra a sessão no servidor: o refresh token deixa de renovar. */
public interface LogoutUseCase {

    void logout(String rawRefreshToken);
}
