package com.revende.backend.identity.application.port;

public interface EmailConfirmationNotifierPort {

    void sendConfirmationLink(String email, String name, String rawToken);
}
