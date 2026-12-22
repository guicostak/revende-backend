package com.revende.backend.identity.adapter.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param from remetente dos e-mails da plataforma
 * @param resetUrl página do frontend que recebe o token, como {@code https://revende.net/redefinir-senha}
 */
@ConfigurationProperties(prefix = "revende.mail")
public record MailProperties(String from, String resetUrl) {}
