package com.revende.backend.identity.application.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "revende.password-reset")
public record PasswordResetProperties(long expirationMs, long cooldownMs) {}
