package com.revende.backend.identity.application.port;

public record ResetPasswordCommand(String rawToken, String newPassword) {

    @Override
    public String toString() {
        return "ResetPasswordCommand[rawToken=***, newPassword=***]";
    }
}
