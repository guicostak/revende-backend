package com.revende.backend.identity.application.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param maxFailures senhas erradas que bloqueiam a chave
 * @param windowMs janela em que elas contam — e duração máxima do bloqueio
 */
@ConfigurationProperties(prefix = "revende.login")
public record LoginAttemptsProperties(int maxFailures, long windowMs) {}
