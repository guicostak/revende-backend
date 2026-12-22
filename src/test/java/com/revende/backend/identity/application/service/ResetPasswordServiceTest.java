package com.revende.backend.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revende.backend.identity.application.InvalidPasswordResetTokenException;
import com.revende.backend.identity.application.port.PasswordHasherPort;
import com.revende.backend.identity.application.port.PasswordResetTokenRepositoryPort;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.RefreshTokenRepositoryPort;
import com.revende.backend.identity.application.port.ResetPasswordCommand;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.PasswordResetToken;
import com.revende.backend.identity.entity.User;
import com.revende.backend.identity.model.AccountStatus;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResetPasswordServiceTest {

    private static final ResetPasswordCommand PEDIDO = new ResetPasswordCommand("token-puro", "senhaNova1");

    @Mock
    private PasswordResetTokenRepositoryPort resetTokens;

    @Mock
    private RefreshTokenRepositoryPort refreshTokens;

    @Mock
    private UserRepositoryPort users;

    @Mock
    private RefreshTokenCodecPort tokenCodec;

    @Mock
    private PasswordHasherPort passwordHasher;

    private ResetPasswordService service;

    @BeforeEach
    void setUp() {
        service = new ResetPasswordService(resetTokens, refreshTokens, users, tokenCodec, passwordHasher);
        when(tokenCodec.hash("token-puro")).thenReturn("hash-do-token");
    }

    private PasswordResetToken token(Instant expiraEm, Instant usadoEm) {
        return PasswordResetToken.builder()
                .id(3L)
                .userId(7L)
                .tokenHash("hash-do-token")
                .expiresAt(expiraEm)
                .usedAt(usadoEm)
                .createdAt(Instant.now())
                .build();
    }

    private User usuario() {
        return User.builder()
                .id(7L)
                .name("Ana")
                .email("ana@exemplo.com")
                .passwordHash("hash-antigo")
                .status(AccountStatus.ACTIVE)
                .build();
    }

    @Test
    void shouldStoreNewHashAndEndEveryOpenSession() {
        User ana = usuario();
        when(resetTokens.findByTokenHash("hash-do-token"))
                .thenReturn(Optional.of(token(Instant.now().plus(10, ChronoUnit.MINUTES), null)));
        when(users.findById(7L)).thenReturn(Optional.of(ana));
        when(resetTokens.markUsedIfAvailable(eq(3L), any())).thenReturn(true);
        when(passwordHasher.hash("senhaNova1")).thenReturn("hash-novo");

        service.resetPassword(PEDIDO);

        assertThat(ana.getPasswordHash()).isEqualTo("hash-novo");
        verify(users).save(ana);
        verify(refreshTokens).revokeAllForUser(eq(7L), any());
        verify(resetTokens).invalidateAllForUser(eq(7L), any());
    }

    @Test
    void shouldRejectUnknownToken() {
        when(resetTokens.findByTokenHash("hash-do-token")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resetPassword(PEDIDO)).isInstanceOf(InvalidPasswordResetTokenException.class);
        verify(users, never()).save(any());
    }

    @Test
    void shouldRejectExpiredToken() {
        when(resetTokens.findByTokenHash("hash-do-token"))
                .thenReturn(Optional.of(token(Instant.now().minus(1, ChronoUnit.MINUTES), null)));

        assertThatThrownBy(() -> service.resetPassword(PEDIDO)).isInstanceOf(InvalidPasswordResetTokenException.class);
        verify(users, never()).save(any());
    }

    @Test
    void shouldRejectTokenAlreadyUsed() {
        when(resetTokens.findByTokenHash("hash-do-token"))
                .thenReturn(Optional.of(token(Instant.now().plus(10, ChronoUnit.MINUTES), Instant.now())));

        assertThatThrownBy(() -> service.resetPassword(PEDIDO)).isInstanceOf(InvalidPasswordResetTokenException.class);
        verify(users, never()).save(any());
    }

    @Test
    void shouldRejectWhenAConcurrentRequestUsedTheTokenFirst() {
        when(resetTokens.findByTokenHash("hash-do-token"))
                .thenReturn(Optional.of(token(Instant.now().plus(10, ChronoUnit.MINUTES), null)));
        when(users.findById(7L)).thenReturn(Optional.of(usuario()));
        when(resetTokens.markUsedIfAvailable(anyLong(), any())).thenReturn(false);

        assertThatThrownBy(() -> service.resetPassword(PEDIDO)).isInstanceOf(InvalidPasswordResetTokenException.class);
        verify(users, never()).save(any());
        verify(refreshTokens, never()).revokeAllForUser(anyLong(), any());
    }
}
