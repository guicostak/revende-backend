package com.revende.backend.identity.adapter.persistence;

import com.revende.backend.identity.entity.PasswordResetToken;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasswordResetTokenJpaRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    boolean existsByUserIdAndCreatedAtAfter(Long userId, Instant momento);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            """
            update PasswordResetToken t
               set t.usedAt = :momento
             where t.id = :id
               and t.usedAt is null
            """)
    int markUsedIfAvailable(@Param("id") Long id, @Param("momento") Instant momento);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            """
            update PasswordResetToken t
               set t.usedAt = :momento
             where t.userId = :userId
               and t.usedAt is null
            """)
    void invalidateAllForUser(@Param("userId") Long userId, @Param("momento") Instant momento);
}
