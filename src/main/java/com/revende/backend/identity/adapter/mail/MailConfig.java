package com.revende.backend.identity.adapter.mail;

import com.revende.backend.identity.application.service.PasswordResetProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * O envio é assíncrono por segurança, não só por desempenho: se a resposta demorasse o
 * tempo de falar com o SMTP só quando a conta existe, o relógio revelaria quem tem conta.
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties({MailProperties.class, PasswordResetProperties.class})
public class MailConfig {}
