package com.revende.backend.identity.application;

public class InvalidEmailConfirmationTokenException extends RuntimeException {

    public InvalidEmailConfirmationTokenException() {
        super("Este link de confirmação é inválido ou expirou. Peça um novo em Minha conta.");
    }
}
