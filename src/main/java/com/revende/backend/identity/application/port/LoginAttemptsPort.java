package com.revende.backend.identity.application.port;

import java.time.Duration;
import java.util.Optional;

/**
 * Contagem de senhas erradas por chave (e-mail + origem). Barra adivinhação de senha:
 * sem ela, nada impede tentar milhares de senhas seguidas na mesma conta.
 */
public interface LoginAttemptsPort {

    /** Se a chave está bloqueada, por quanto tempo ainda. */
    Optional<Duration> blockedFor(String key);

    void recordFailure(String key);

    /** Login certo zera a contagem. */
    void clear(String key);
}
