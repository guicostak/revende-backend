package com.revende.backend.identity.adapter.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.revende.backend.identity.application.service.LoginAttemptsProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Postgres real: a janela é uma consulta com OFFSET e data, e é aí que o SQL erraria. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class LoginAttemptsPersistenceAdapterTest {

    private static final String CHAVE = "ana@exemplo.com|203.0.113.7";

    @Container
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    /** Relógio que o teste adianta à mão. */
    private static final class RelogioDeTeste extends Clock {
        private Instant agora = Instant.parse("2026-12-22T12:00:00Z");

        void avancar(Duration tempo) {
            agora = agora.plus(tempo);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    @Autowired
    private JdbcTemplate jdbc;

    private final RelogioDeTeste relogio = new RelogioDeTeste();
    private LoginAttemptsPersistenceAdapter tentativas;

    @BeforeEach
    void setUp() {
        tentativas = new LoginAttemptsPersistenceAdapter(
                jdbc, new LoginAttemptsProperties(5, Duration.ofMinutes(15).toMillis()), relogio);
    }

    private void errar(int vezes) {
        for (int i = 0; i < vezes; i++) {
            tentativas.recordFailure(CHAVE);
        }
    }

    @Test
    void shouldBlockOnlyAtTheFifthFailure() {
        errar(4);
        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();

        errar(1);
        assertThat(tentativas.blockedFor(CHAVE)).contains(Duration.ofMinutes(15));
    }

    @Test
    void shouldReleaseWhenTheOldestFailureOfTheBlockLeavesTheWindow() {
        for (int i = 0; i < 5; i++) {
            tentativas.recordFailure(CHAVE);
            relogio.avancar(Duration.ofMinutes(1));
        }
        // A primeira das cinco foi há 5 minutos: faltam 10 para ela sair da janela.
        assertThat(tentativas.blockedFor(CHAVE)).contains(Duration.ofMinutes(10));

        relogio.avancar(Duration.ofMinutes(10));
        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();
    }

    @Test
    void shouldForgetFailuresOlderThanTheWindow() {
        errar(4);
        relogio.avancar(Duration.ofMinutes(16));
        errar(1);

        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();
        // As vencidas saem da tabela no registro seguinte.
        assertThat(jdbc.queryForObject("SELECT count(*) FROM login_failures", Long.class))
                .isEqualTo(1);
    }

    @Test
    void shouldKeepEachEmailAndOriginApart() {
        errar(5);

        // Um estranho errando a senha da Ana não tranca a Ana em outro lugar.
        assertThat(tentativas.blockedFor("ana@exemplo.com|198.51.100.4")).isEmpty();
        assertThat(tentativas.blockedFor("bia@exemplo.com|203.0.113.7")).isEmpty();
    }

    @Test
    void shouldStartOverAfterClear() {
        errar(5);
        tentativas.clear(CHAVE);

        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();
    }

    @Test
    void shouldNotStoreTheEmailOrTheAddress() {
        errar(1);

        String guardado = jdbc.queryForObject("SELECT key_hash FROM login_failures", String.class);
        assertThat(guardado).hasSize(64).doesNotContain("ana").doesNotContain("203.0.113.7");
    }
}
