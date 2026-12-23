package com.revende.backend.identity.adapter.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Slf4j
@RequiredArgsConstructor
public class SmtpEmailSender implements EmailSender {

    private final JavaMailSender mailSender;
    private final String from;

    @Override
    public void send(EmailMessage message) {
        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(from);
        mensagem.setTo(message.to());
        mensagem.setSubject(message.subject());
        mensagem.setText(message.text());
        try {
            mailSender.send(mensagem);
        } catch (MailException e) {
            // Sem destinatário, assunto nem link no log: só o suficiente para saber que falhou.
            log.error("Falha ao enviar e-mail por SMTP: {}", e.getClass().getSimpleName());
        }
    }
}
