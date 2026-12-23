package com.revende.backend.identity.adapter.mail;

import com.revende.backend.identity.application.port.PasswordResetNotifierPort;
import com.revende.backend.identity.application.service.PasswordResetProperties;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PasswordResetMailNotifier implements PasswordResetNotifierPort {

    private static final String ASSUNTO = "Redefina sua senha da Revende";

    private final EmailSender sender;
    private final MailProperties mailProperties;
    private final PasswordResetProperties resetProperties;

    @Async
    @Override
    public void sendResetLink(String email, String name, String rawToken) {
        String link = mailProperties.resetUrl() + "?token=" + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
        sender.send(new EmailMessage(email, ASSUNTO, corpo(name, link)));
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
