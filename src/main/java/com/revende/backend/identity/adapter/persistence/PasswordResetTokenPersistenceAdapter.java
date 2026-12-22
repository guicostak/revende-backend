package com.revende.backend.identity.adapter.persistence;

import com.revende.backend.identity.application.port.PasswordResetTokenRepositoryPort;
import com.revende.backend.identity.entity.PasswordResetToken;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PasswordResetTokenPersistenceAdapter implements PasswordResetTokenRepositoryPort {

    private final PasswordResetTokenJpaRepository repository;

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        return repository.save(token);
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash);
    }

    @Override
    public boolean existsCreatedForUserAfter(Long userId, Instant momento) {
        return repository.existsByUserIdAndCreatedAtAfter(userId, momento);
    }

    @Override
    public boolean markUsedIfAvailable(Long tokenId, Instant momento) {
        return repository.markUsedIfAvailable(tokenId, momento) == 1;
    }

    @Override
    public void invalidateAllForUser(Long userId, Instant momento) {
        repository.invalidateAllForUser(userId, momento);
    }
}
