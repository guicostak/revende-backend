package com.revende.backend.identity.adapter.mail;

import com.revende.backend.identity.application.service.EmailConfirmationProperties;
import com.revende.backend.identity.application.service.PasswordResetProperties;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestClient;

/**
 * O envio é assíncrono por segurança, não só por desempenho: se a resposta demorasse o
 * tempo de falar com o provedor só quando a conta existe, o relógio revelaria quem tem conta.
 *
 * <p>Com {@code RESEND_API_KEY} definida, o e-mail sai pela API do Resend; sem ela, por SMTP
 * (o Mailpit do docker-compose, no ambiente local).
 */
@Slf4j
@Configuration
@EnableAsync
@EnableConfigurationProperties({MailProperties.class, PasswordResetProperties.class, EmailConfirmationProperties.class})
public class MailConfig {

    private static final String TEM_CHAVE_DO_RESEND =
            "T(org.springframework.util.StringUtils).hasText('${revende.mail.resend-api-key:}')";

    @Bean
    @ConditionalOnExpression(TEM_CHAVE_DO_RESEND)
    EmailSender resendEmailSender(@Value("${revende.mail.resend-api-key}") String apiKey, MailProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        log.info("E-mail sai pela API do Resend");
        return new ResendEmailSender(RestClient.builder().requestFactory(requestFactory), apiKey, properties.from());
    }

    @Bean
    @ConditionalOnExpression("!" + TEM_CHAVE_DO_RESEND)
    EmailSender smtpEmailSender(JavaMailSender mailSender, MailProperties properties) {
        log.info("E-mail sai por SMTP");
        return new SmtpEmailSender(mailSender, properties.from());
    }
}
