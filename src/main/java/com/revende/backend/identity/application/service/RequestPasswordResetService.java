package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.port.PasswordResetNotifierPort;
import com.revende.backend.identity.application.port.PasswordResetTokenRepositoryPort;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.RequestPasswordResetUseCase;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.PasswordResetToken;
import com.revende.backend.identity.entity.User;
import com.revende.backend.identity.model.AccountStatus;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Responde igual exista a conta ou não: quem chama nunca descobre se o e-mail está
 * cadastrado. O codec do refresh token serve aqui porque o contrato é o mesmo — valor
 * aleatório de 256 bits, guardado só como SHA-256.
 */
@Service
@RequiredArgsConstructor
public class RequestPasswordResetService implements RequestPasswordResetUseCase {

    private final UserRepositoryPort users;
    private final PasswordResetTokenRepositoryPort resetTokens;
    private final RefreshTokenCodecPort tokenCodec;
    private final PasswordResetNotifierPort notifier;
    private final PasswordResetProperties properties;

    @Override
    @Transactional
    public void requestReset(String email) {
        Instant agora = Instant.now();

        Optional<User> encontrado = users.findByEmail(EmailNormalizer.normalize(email));
        if (encontrado.isEmpty() || encontrado.get().getStatus() != AccountStatus.ACTIVE) {
            return;
        }
        User user = encontrado.get();

        // Sem o intervalo, o endpoint vira uma forma de lotar a caixa de entrada de alguém.
        if (resetTokens.existsCreatedForUserAfter(user.getId(), agora.minusMillis(properties.cooldownMs()))) {
            return;
        }

        resetTokens.invalidateAllForUser(user.getId(), agora);

        String tokenPuro = tokenCodec.generate();
        resetTokens.save(PasswordResetToken.builder()
                .userId(user.getId())
                .tokenHash(tokenCodec.hash(tokenPuro))
                .expiresAt(agora.plusMillis(properties.expirationMs()))
                .createdAt(agora)
                .build());

        notifier.sendResetLink(user.getEmail(), user.getName(), tokenPuro);
    }
}
