package com.revende.backend.identity.application.port;

public interface PasswordResetNotifierPort {

    void sendResetLink(String email, String name, String rawToken);
}
