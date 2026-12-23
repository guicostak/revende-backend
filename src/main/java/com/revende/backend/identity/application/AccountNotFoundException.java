package com.revende.backend.identity.application;

/** Token válido de uma conta que não existe mais: para quem chama, a sessão acabou. */
public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException() {
        super("Sua sessão terminou. Entre de novo.");
    }
}
