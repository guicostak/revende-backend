package com.revende.backend.identity.adapter.mail;

/**
 * Como o e-mail sai. Duas implementações: SMTP no ambiente local (Mailpit) e a API HTTPS
 * do Resend em produção, porque o plano gratuito do Render bloqueia as portas de SMTP.
 * Falha de envio é registrada e engolida: quem chama já respondeu à pessoa.
 */
public interface EmailSender {

    void send(EmailMessage message);
}
