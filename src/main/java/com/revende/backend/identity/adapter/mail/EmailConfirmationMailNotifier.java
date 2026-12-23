package com.revende.backend.identity.adapter.mail;

import com.revende.backend.identity.application.port.EmailConfirmationNotifierPort;
import com.revende.backend.identity.application.service.EmailConfirmationProperties;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailConfirmationMailNotifier implements EmailConfirmationNotifierPort {

    private static final String ASSUNTO = "Confirme seu e-mail na Revende";

    private final EmailSender sender;
    private final MailProperties mailProperties;
    private final EmailConfirmationProperties properties;

    @Async
    @Override
    public void sendConfirmationLink(String email, String name, String rawToken) {
        String link = mailProperties.confirmUrl() + "?token=" + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
        sender.send(new EmailMessage(email, ASSUNTO, corpo(name, link)));
    }

    private String corpo(String name, String link) {
        long horas = Duration.ofMillis(properties.expirationMs()).toHours();
        return """
                Olá, %s.

                Sua conta na Revende foi criada. Para poder anunciar e comprar ingressos,
                confirme que este e-mail é seu abrindo o link abaixo:

                %s

                O link vale por %d horas. Se ele vencer, abra-o mesmo assim: a página
                deixa você pedir outro.

                Se você não criou uma conta na Revende, ignore este e-mail.

                Revende
                """
                .formatted(name, link, horas);
    }
}
