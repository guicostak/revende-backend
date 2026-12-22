package com.revende.backend.shared.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "revende.jwt")
/**
 * @param refreshExpirationMs vida do refresh token com "manter conectado"
 * @param sessionRefreshExpirationMs vida do refresh token sem "manter conectado"
 */
public record JwtProperties(
        String secret, long expirationMs, long refreshExpirationMs, long sessionRefreshExpirationMs) {}
