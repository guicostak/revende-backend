package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.port.EmailConfirmationNotifierPort;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.User;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Gera o link e manda o e-mail. Usado no cadastro e no "reenviar". O codec do refresh
 * token serve porque o contrato é o mesmo: 256 bits aleatórios, guardados só como SHA-256.
 * Um link novo substitui o anterior.
 */
@Component
@RequiredArgsConstructor
public class EmailConfirmationIssuer {

    private final UserRepositoryPort users;
    private final RefreshTokenCodecPort tokenCodec;
    private final EmailConfirmationNotifierPort notifier;
    private final EmailConfirmationProperties properties;

    public void issue(User user, Instant agora) {
        String tokenPuro = tokenCodec.generate();
        user.setEmailVerificationTokenHash(tokenCodec.hash(tokenPuro));
        user.setEmailVerificationExpiresAt(agora.plusMillis(properties.expirationMs()));
        user.setEmailVerificationSentAt(agora);
        user.setUpdatedAt(agora);
        users.save(user);

        notifier.sendConfirmationLink(user.getEmail(), user.getName(), tokenPuro);
    }
}
