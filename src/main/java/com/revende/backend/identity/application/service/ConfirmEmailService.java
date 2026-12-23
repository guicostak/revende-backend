package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.InvalidEmailConfirmationTokenException;
import com.revende.backend.identity.application.port.ConfirmEmailUseCase;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.User;
import com.revende.backend.identity.model.AccountStatus;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConfirmEmailService implements ConfirmEmailUseCase {

    private final UserRepositoryPort users;
    private final RefreshTokenCodecPort tokenCodec;

    @Override
    @Transactional
    public void confirm(String rawToken) {
        Instant agora = Instant.now();

        User user = users.findByEmailVerificationTokenHash(tokenCodec.hash(rawToken))
                .orElseThrow(InvalidEmailConfirmationTokenException::new);
        if (user.getStatus() != AccountStatus.ACTIVE
                || !user.getEmailVerificationExpiresAt().isAfter(agora)) {
            throw new InvalidEmailConfirmationTokenException();
        }

        user.setEmailVerified(true);
        user.setEmailVerifiedAt(agora);
        // O link morre ao ser usado; a data do envio fica, porque mede o intervalo entre envios.
        user.setEmailVerificationTokenHash(null);
        user.setEmailVerificationExpiresAt(null);
        user.setUpdatedAt(agora);
        users.save(user);
    }
}
