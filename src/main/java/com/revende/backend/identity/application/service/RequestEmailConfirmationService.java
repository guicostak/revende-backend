package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.AccountNotFoundException;
import com.revende.backend.identity.application.EmailConfirmationCooldownException;
import com.revende.backend.identity.application.port.RequestEmailConfirmationUseCase;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.User;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RequestEmailConfirmationService implements RequestEmailConfirmationUseCase {

    private final UserRepositoryPort users;
    private final EmailConfirmationIssuer issuer;
    private final EmailConfirmationProperties properties;

    @Override
    @Transactional
    public void requestNew(Long userId) {
        Instant agora = Instant.now();
        User user = users.findById(userId).orElseThrow(AccountNotFoundException::new);
        if (user.isEmailVerified()) {
            return;
        }

        // Sem o intervalo, o botão vira uma forma de lotar a caixa de entrada.
        Instant liberaEm = user.getEmailVerificationSentAt() == null
                ? agora
                : user.getEmailVerificationSentAt().plusMillis(properties.cooldownMs());
        if (liberaEm.isAfter(agora)) {
            throw new EmailConfirmationCooldownException(Duration.between(agora, liberaEm));
        }

        issuer.issue(user, agora);
    }
}
