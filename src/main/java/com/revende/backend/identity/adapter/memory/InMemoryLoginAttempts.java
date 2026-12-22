package com.revende.backend.identity.adapter.memory;

import com.revende.backend.identity.application.port.LoginAttemptsPort;
import com.revende.backend.identity.application.service.LoginAttemptsProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Contagem em memória, por janela deslizante.
 *
 * Em memória porque hoje há uma instância só, e o que se perde num reinício — no Render,
 * depois de 15 minutos parado — já teria saído da janela de qualquer jeito. Com mais de
 * uma instância, a contagem passa para um lugar compartilhado (banco ou Redis): cada
 * instância contaria sozinha e o limite efetivo se multiplicaria.
 */
@Component
@EnableConfigurationProperties(LoginAttemptsProperties.class)
public class InMemoryLoginAttempts implements LoginAttemptsPort {

    /** Acima disso, cada registro varre as chaves vencidas, para a memória não crescer sem fim. */
    private static final int LIMPEZA_ACIMA_DE = 10_000;

    private final Map<String, Deque<Instant>> falhas = new ConcurrentHashMap<>();
    private final LoginAttemptsProperties properties;
    private final Clock clock;

    public InMemoryLoginAttempts(LoginAttemptsProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public Optional<Duration> blockedFor(String key) {
        Deque<Instant> registro = falhas.get(key);
        if (registro == null) {
            return Optional.empty();
        }
        synchronized (registro) {
            Instant agora = clock.instant();
            descartarVencidas(registro, agora);
            if (registro.size() < properties.maxFailures()) {
                return Optional.empty();
            }
            // Libera quando a falha mais antiga da janela sair dela.
            return Optional.of(Duration.between(agora, registro.peekFirst().plus(janela())));
        }
    }

    @Override
    public void recordFailure(String key) {
        Instant agora = clock.instant();
        Deque<Instant> registro = falhas.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (registro) {
            descartarVencidas(registro, agora);
            registro.addLast(agora);
            while (registro.size() > properties.maxFailures()) {
                registro.removeFirst();
            }
        }
        if (falhas.size() > LIMPEZA_ACIMA_DE) {
            falhas.entrySet().removeIf(entrada -> {
                synchronized (entrada.getValue()) {
                    descartarVencidas(entrada.getValue(), agora);
                    return entrada.getValue().isEmpty();
                }
            });
        }
    }

    @Override
    public void clear(String key) {
        falhas.remove(key);
    }

    private void descartarVencidas(Deque<Instant> registro, Instant agora) {
        Instant limite = agora.minus(janela());
        while (!registro.isEmpty() && !registro.peekFirst().isAfter(limite)) {
            registro.removeFirst();
        }
    }

    private Duration janela() {
        return Duration.ofMillis(properties.windowMs());
    }
}
