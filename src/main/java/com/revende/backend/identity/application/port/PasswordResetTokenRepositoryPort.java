package com.revende.backend.identity.application.port;

import com.revende.backend.identity.entity.PasswordResetToken;
import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepositoryPort {

    PasswordResetToken save(PasswordResetToken token);

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    boolean existsCreatedForUserAfter(Long userId, Instant momento);

    boolean markUsedIfAvailable(Long tokenId, Instant momento);

    void invalidateAllForUser(Long userId, Instant momento);
}
