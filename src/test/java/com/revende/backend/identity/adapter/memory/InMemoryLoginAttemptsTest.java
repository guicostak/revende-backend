package com.revende.backend.identity.adapter.memory;

import static org.assertj.core.api.Assertions.assertThat;

import com.revende.backend.identity.application.service.LoginAttemptsProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class InMemoryLoginAttemptsTest {

    private static final String CHAVE = "ana@exemplo.com|203.0.113.7";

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
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }

    private final RelogioDeTeste relogio = new RelogioDeTeste();
    private final InMemoryLoginAttempts tentativas = new InMemoryLoginAttempts(
            new LoginAttemptsProperties(5, Duration.ofMinutes(15).toMillis()), relogio);

    @Test
    void shouldBlockOnlyAtTheFifthFailure() {
        for (int i = 0; i < 4; i++) {
            tentativas.recordFailure(CHAVE);
        }
        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();

        tentativas.recordFailure(CHAVE);
        assertThat(tentativas.blockedFor(CHAVE)).contains(Duration.ofMinutes(15));
    }

    @Test
    void shouldReleaseWhenTheOldestFailureLeavesTheWindow() {
        for (int i = 0; i < 5; i++) {
            tentativas.recordFailure(CHAVE);
            relogio.avancar(Duration.ofMinutes(1));
        }
        // A primeira falha foi há 5 minutos: faltam 10 para ela sair da janela.
        assertThat(tentativas.blockedFor(CHAVE)).contains(Duration.ofMinutes(10));

        relogio.avancar(Duration.ofMinutes(10));
        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();
    }

    @Test
    void shouldForgetFailuresOlderThanTheWindow() {
        for (int i = 0; i < 4; i++) {
            tentativas.recordFailure(CHAVE);
        }
        relogio.avancar(Duration.ofMinutes(16));
        tentativas.recordFailure(CHAVE);

        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();
    }

    @Test
    void shouldKeepEachEmailAndOriginApart() {
        for (int i = 0; i < 5; i++) {
            tentativas.recordFailure(CHAVE);
        }

        // Um estranho errando a senha da Ana não tranca a Ana em outro lugar.
        assertThat(tentativas.blockedFor("ana@exemplo.com|198.51.100.4")).isEmpty();
        assertThat(tentativas.blockedFor("bia@exemplo.com|203.0.113.7")).isEmpty();
    }

    @Test
    void shouldStartOverAfterClear() {
        for (int i = 0; i < 5; i++) {
            tentativas.recordFailure(CHAVE);
        }
        tentativas.clear(CHAVE);

        assertThat(tentativas.blockedFor(CHAVE)).isEmpty();
    }
}
