package com.revende.backend.identity.application.port;

/**
 * @param rememberMe "manter conectado" marcado
 * @param origin de onde veio a tentativa (IP), para o limite de tentativas
 */
public record LoginCommand(String email, String rawPassword, boolean rememberMe, String origin) {}
