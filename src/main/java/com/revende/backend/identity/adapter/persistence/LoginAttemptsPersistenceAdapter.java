package com.revende.backend.identity.adapter.persistence;

import com.revende.backend.identity.application.port.LoginAttemptsPort;
import com.revende.backend.identity.application.service.LoginAttemptsProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Contagem de senhas erradas no banco, por janela deslizante: bloqueia quando há
 * `maxFailures` falhas nos últimos `windowMs`, e libera quando a mais antiga sai da janela.
 *
 * No banco, e não na memória, para a contagem sobreviver a reinício (no Render, a cada 15
 * minutos parado) e valer igual em todas as instâncias — com a contagem em memória, cada
 * instância contaria sozinha e o limite efetivo se multiplicaria.
 *
 * JDBC direto, sem entidade: é uma tabela de contagem, sem regra nem ciclo de vida.
 */
@Component
@EnableConfigurationProperties(LoginAttemptsProperties.class)
public class LoginAttemptsPersistenceAdapter implements LoginAttemptsPort {

    private final JdbcTemplate jdbc;
    private final LoginAttemptsProperties properties;
    private final Clock clock;

    public LoginAttemptsPersistenceAdapter(JdbcTemplate jdbc, LoginAttemptsProperties properties, Clock clock) {
        this.jdbc = jdbc;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public Optional<Duration> blockedFor(String key) {
        Instant agora = clock.instant();
        // A `maxFailures`-ésima falha mais recente da janela: se existe, a chave está
        // bloqueada até ela sair da janela.
        Timestamp falha = jdbc
                .query(
                        """
                        SELECT failed_at FROM login_failures
                         WHERE key_hash = ? AND failed_at > ?
                         ORDER BY failed_at DESC
                         OFFSET ? LIMIT 1
                        """,
                        (rs, i) -> rs.getTimestamp(1),
                        hash(key),
                        Timestamp.from(agora.minus(janela())),
                        properties.maxFailures() - 1)
                .stream()
                .findFirst()
                .orElse(null);
        if (falha == null) {
            return Optional.empty();
        }
        return Optional.of(Duration.between(agora, falha.toInstant().plus(janela())));
    }

    @Override
    public void recordFailure(String key) {
        Instant agora = clock.instant();
        jdbc.update("INSERT INTO login_failures (key_hash, failed_at) VALUES (?, ?)", hash(key), Timestamp.from(agora));
        // Falha é rara e o índice por data torna isto barato: limpar aqui dispensa uma tarefa agendada.
        jdbc.update("DELETE FROM login_failures WHERE failed_at <= ?", Timestamp.from(agora.minus(janela())));
    }

    @Override
    public void clear(String key) {
        jdbc.update("DELETE FROM login_failures WHERE key_hash = ?", hash(key));
    }

    private Duration janela() {
        return Duration.ofMillis(properties.windowMs());
    }

    private static String hash(String key) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 é obrigatório em toda JVM", e);
        }
    }
}
