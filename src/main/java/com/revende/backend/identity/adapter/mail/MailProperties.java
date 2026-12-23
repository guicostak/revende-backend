package com.revende.backend.identity.adapter.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * A chave do Resend não entra aqui: um record imprime todos os campos no {@code toString}.
 *
 * @param from remetente dos e-mails da plataforma
 * @param resetUrl página do frontend que recebe o token, como {@code https://revende.net/redefinir-senha}
 * @param confirmUrl página do frontend que confirma o e-mail, como {@code https://revende.net/confirmar-email}
 */
@ConfigurationProperties(prefix = "revende.mail")
public record MailProperties(String from, String resetUrl, String confirmUrl) {}
