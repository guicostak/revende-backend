package com.revende.backend.identity.application.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "revende.email-confirmation")
public record EmailConfirmationProperties(long expirationMs, long cooldownMs) {}
