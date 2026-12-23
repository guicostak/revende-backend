package com.revende.backend.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revende.backend.identity.application.EmailConfirmationCooldownException;
import com.revende.backend.identity.application.InvalidEmailConfirmationTokenException;
import com.revende.backend.identity.application.port.EmailConfirmationNotifierPort;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.UserRepositoryPort;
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
class EmailConfirmationServicesTest {

    private static final EmailConfirmationProperties PROPRIEDADES =
            new EmailConfirmationProperties(172_800_000, 60_000);

    @Mock
    private UserRepositoryPort users;

    @Mock
    private RefreshTokenCodecPort tokenCodec;

    @Mock
    private EmailConfirmationNotifierPort notifier;

    private EmailConfirmationIssuer issuer;

    @BeforeEach
    void setUp() {
        issuer = new EmailConfirmationIssuer(users, tokenCodec, notifier, PROPRIEDADES);
    }

    private static User conta() {
        return User.builder()
                .id(7L)
                .name("Ana Souza")
                .email("ana@exemplo.com")
                .status(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build();
    }

    @Test
    void shouldStoreOnlyTheHashAndSendTheRawToken() {
        when(tokenCodec.generate()).thenReturn("token-puro");
        when(tokenCodec.hash("token-puro")).thenReturn("hash");
        User user = conta();
        Instant agora = Instant.now();

        issuer.issue(user, agora);

        assertThat(user.getEmailVerificationTokenHash()).isEqualTo("hash");
        assertThat(user.getEmailVerificationExpiresAt()).isEqualTo(agora.plus(48, ChronoUnit.HOURS));
        assertThat(user.getEmailVerificationSentAt()).isEqualTo(agora);
        verify(users).save(user);
        verify(notifier).sendConfirmationLink("ana@exemplo.com", "Ana Souza", "token-puro");
    }

    @Test
    void shouldConfirmAndKillTheLink() {
        User user = conta();
        user.setEmailVerificationTokenHash("hash");
        user.setEmailVerificationExpiresAt(Instant.now().plusSeconds(60));
        when(tokenCodec.hash("token-puro")).thenReturn("hash");
        when(users.findByEmailVerificationTokenHash("hash")).thenReturn(Optional.of(user));

        new ConfirmEmailService(users, tokenCodec).confirm("token-puro");

        assertThat(user.isEmailVerified()).isTrue();
        assertThat(user.getEmailVerifiedAt()).isNotNull();
        assertThat(user.getEmailVerificationTokenHash()).isNull();
        verify(users).save(user);
    }

    @Test
    void shouldRejectAnExpiredOrUnknownLink() {
        User user = conta();
        user.setEmailVerificationTokenHash("hash");
        user.setEmailVerificationExpiresAt(Instant.now().minusSeconds(1));
        when(tokenCodec.hash(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(users.findByEmailVerificationTokenHash("hash")).thenReturn(Optional.of(user));
        when(users.findByEmailVerificationTokenHash("outro")).thenReturn(Optional.empty());
        ConfirmEmailService service = new ConfirmEmailService(users, tokenCodec);

        assertThatThrownBy(() -> service.confirm("hash")).isInstanceOf(InvalidEmailConfirmationTokenException.class);
        assertThatThrownBy(() -> service.confirm("outro")).isInstanceOf(InvalidEmailConfirmationTokenException.class);
        assertThat(user.isEmailVerified()).isFalse();
    }

    @Test
    void shouldNotSendAgainToAConfirmedAccount() {
        User user = conta();
        user.setEmailVerified(true);
        when(users.findById(7L)).thenReturn(Optional.of(user));

        new RequestEmailConfirmationService(users, issuer, PROPRIEDADES).requestNew(7L);

        verify(notifier, never()).sendConfirmationLink(anyString(), anyString(), anyString());
    }

    @Test
    void shouldWaitAMinuteBetweenTwoEmails() {
        User user = conta();
        user.setEmailVerificationSentAt(Instant.now().minusSeconds(10));
        when(users.findById(7L)).thenReturn(Optional.of(user));
        RequestEmailConfirmationService service = new RequestEmailConfirmationService(users, issuer, PROPRIEDADES);

        assertThatThrownBy(() -> service.requestNew(7L))
                .isInstanceOf(EmailConfirmationCooldownException.class)
                .satisfies(e -> assertThat(((EmailConfirmationCooldownException) e)
                                .getRetryAfter()
                                .toSeconds())
                        .isBetween(45L, 50L));
        verify(users, never()).save(any());
    }

    @Test
    void shouldSendANewLinkAfterTheInterval() {
        User user = conta();
        user.setEmailVerificationSentAt(Instant.now().minusSeconds(61));
        when(users.findById(7L)).thenReturn(Optional.of(user));
        when(tokenCodec.generate()).thenReturn("novo");
        when(tokenCodec.hash("novo")).thenReturn("hash-novo");

        new RequestEmailConfirmationService(users, issuer, PROPRIEDADES).requestNew(7L);

        assertThat(user.getEmailVerificationTokenHash()).isEqualTo("hash-novo");
        verify(notifier).sendConfirmationLink("ana@exemplo.com", "Ana Souza", "novo");
    }
}
