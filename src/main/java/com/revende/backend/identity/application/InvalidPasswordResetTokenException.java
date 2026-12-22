package com.revende.backend.identity.application;

public class InvalidPasswordResetTokenException extends RuntimeException {

    public InvalidPasswordResetTokenException() {
        super("Este link de redefinição é inválido ou expirou. Peça um novo.");
    }
}
