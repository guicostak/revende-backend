package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.InvalidPasswordResetTokenException;
import com.revende.backend.identity.application.port.PasswordHasherPort;
import com.revende.backend.identity.application.port.PasswordResetTokenRepositoryPort;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.RefreshTokenRepositoryPort;
import com.revende.backend.identity.application.port.ResetPasswordCommand;
import com.revende.backend.identity.application.port.ResetPasswordUseCase;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.PasswordResetToken;
import com.revende.backend.identity.entity.User;
import com.revende.backend.identity.model.AccountStatus;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResetPasswordService implements ResetPasswordUseCase {

    private final PasswordResetTokenRepositoryPort resetTokens;
    private final RefreshTokenRepositoryPort refreshTokens;
    private final UserRepositoryPort users;
    private final RefreshTokenCodecPort tokenCodec;
    private final PasswordHasherPort passwordHasher;

    @Override
    @Transactional
    public void resetPassword(ResetPasswordCommand command) {
        Instant agora = Instant.now();

        PasswordResetToken guardado = resetTokens
                .findByTokenHash(tokenCodec.hash(command.rawToken()))
                .orElseThrow(InvalidPasswordResetTokenException::new);

        if (guardado.isUsed() || guardado.isExpiredAt(agora)) {
            throw new InvalidPasswordResetTokenException();
        }

        User user = users.findById(guardado.getUserId()).orElseThrow(InvalidPasswordResetTokenException::new);
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidPasswordResetTokenException();
        }

        // Atômico no banco: dois envios do mesmo link ao mesmo tempo, só um troca a senha.
        if (!resetTokens.markUsedIfAvailable(guardado.getId(), agora)) {
            throw new InvalidPasswordResetTokenException();
        }

        user.setPasswordHash(passwordHasher.hash(command.newPassword()));
        user.setUpdatedAt(agora);
        users.save(user);

        // Quem pede nova senha pode estar tirando alguém da conta: toda sessão aberta cai.
        refreshTokens.revokeAllForUser(user.getId(), agora);
        resetTokens.invalidateAllForUser(user.getId(), agora);
    }
}
