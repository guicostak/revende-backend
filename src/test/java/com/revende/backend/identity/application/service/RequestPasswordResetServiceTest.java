package com.revende.backend.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revende.backend.identity.application.port.PasswordResetNotifierPort;
import com.revende.backend.identity.application.port.PasswordResetTokenRepositoryPort;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.PasswordResetToken;
import com.revende.backend.identity.entity.User;
import com.revende.backend.identity.model.AccountStatus;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequestPasswordResetServiceTest {

    private static final long TRINTA_MINUTOS = 1_800_000L;

    @Mock
    private UserRepositoryPort users;

    @Mock
    private PasswordResetTokenRepositoryPort resetTokens;

    @Mock
    private RefreshTokenCodecPort tokenCodec;

    @Mock
    private PasswordResetNotifierPort notifier;

    private RequestPasswordResetService service;

    @BeforeEach
    void setUp() {
        service = new RequestPasswordResetService(
                users, resetTokens, tokenCodec, notifier, new PasswordResetProperties(TRINTA_MINUTOS, 60_000L));
    }

    private User usuario(AccountStatus status) {
        return User.builder()
                .id(7L)
                .name("Ana")
                .email("ana@exemplo.com")
                .status(status)
                .build();
    }

    @Test
    void shouldSaveOnlyTheHashAndSendTheRawTokenToTheOwner() {
        when(users.findByEmail("ana@exemplo.com")).thenReturn(Optional.of(usuario(AccountStatus.ACTIVE)));
        when(tokenCodec.generate()).thenReturn("token-puro");
        when(tokenCodec.hash("token-puro")).thenReturn("hash-do-token");

        Instant antes = Instant.now();
        service.requestReset("  Ana@Exemplo.com ");

        ArgumentCaptor<PasswordResetToken> salvo = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokens).save(salvo.capture());
        assertThat(salvo.getValue().getTokenHash()).isEqualTo("hash-do-token");
        assertThat(salvo.getValue().getUserId()).isEqualTo(7L);
        assertThat(salvo.getValue().getExpiresAt()).isAfterOrEqualTo(antes.plusMillis(TRINTA_MINUTOS));

        verify(resetTokens).invalidateAllForUser(eq(7L), any());
        verify(notifier).sendResetLink("ana@exemplo.com", "Ana", "token-puro");
    }

    @Test
    void shouldDoNothingWhenEmailHasNoAccount() {
        when(users.findByEmail("ninguem@exemplo.com")).thenReturn(Optional.empty());

        service.requestReset("ninguem@exemplo.com");

        verify(resetTokens, never()).save(any());
        verify(notifier, never()).sendResetLink(anyString(), anyString(), anyString());
    }

    @Test
    void shouldDoNothingWhenAccountIsNotActive() {
        when(users.findByEmail("ana@exemplo.com")).thenReturn(Optional.of(usuario(AccountStatus.BLOCKED)));

        service.requestReset("ana@exemplo.com");

        verify(resetTokens, never()).save(any());
        verify(notifier, never()).sendResetLink(anyString(), anyString(), anyString());
    }

    @Test
    void shouldNotSendAnotherEmailInsideTheCooldown() {
        when(users.findByEmail("ana@exemplo.com")).thenReturn(Optional.of(usuario(AccountStatus.ACTIVE)));
        when(resetTokens.existsCreatedForUserAfter(anyLong(), any())).thenReturn(true);

        service.requestReset("ana@exemplo.com");

        verify(resetTokens, never()).save(any());
        verify(notifier, never()).sendResetLink(anyString(), anyString(), anyString());
    }
}
