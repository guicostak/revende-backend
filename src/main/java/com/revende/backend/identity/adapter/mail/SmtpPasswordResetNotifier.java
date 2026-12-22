package com.revende.backend.identity.adapter.mail;

import com.revende.backend.identity.application.port.PasswordResetNotifierPort;
import com.revende.backend.identity.application.service.PasswordResetProperties;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmtpPasswordResetNotifier implements PasswordResetNotifierPort {

    private static final String ASSUNTO = "Redefina sua senha da Revende";

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;
    private final PasswordResetProperties resetProperties;

    @Async
    @Override
    public void sendResetLink(String email, String name, String rawToken) {
        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(mailProperties.from());
        mensagem.setTo(email);
        mensagem.setSubject(ASSUNTO);
        mensagem.setText(corpo(name, link(rawToken)));

        try {
            mailSender.send(mensagem);
        } catch (MailException e) {
            // Sem e-mail, token ou link no log: só o suficiente para saber que o SMTP falhou.
            log.error(
                    "Falha ao enviar o e-mail de redefinição de senha: {}",
                    e.getClass().getSimpleName());
        }
    }

    private String link(String rawToken) {
        return mailProperties.resetUrl() + "?token=" + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
    }

    private String corpo(String name, String link) {
        long minutos = Duration.ofMillis(resetProperties.expirationMs()).toMinutes();
        return """
                Olá, %s.

                Recebemos um pedido para redefinir a senha da sua conta na Revende.
                Para criar uma senha nova, abra o link abaixo:

                %s

                O link vale por %d minutos e só pode ser usado uma vez.

                Se não foi você, ignore este e-mail: sua senha continua a mesma.

                Revende
                """
                .formatted(name, link, minutos);
    }
}
