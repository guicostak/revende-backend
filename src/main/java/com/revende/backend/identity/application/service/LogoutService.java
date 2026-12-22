package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.port.LogoutUseCase;
import com.revende.backend.identity.application.port.RefreshTokenCodecPort;
import com.revende.backend.identity.application.port.RefreshTokenRepositoryPort;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * "Sair". Sem isto, sair só apagava os tokens do navegador: uma cópia do refresh token
 * feita antes continuava renovando a sessão até vencer.
 *
 * Revoga só o token desta sessão — sair no celular não derruba o computador. Token
 * desconhecido, vencido ou já revogado não é erro: o resultado pedido (a sessão não
 * renova mais) já vale.
 */
@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutUseCase {

    private final RefreshTokenRepositoryPort refreshTokens;
    private final RefreshTokenCodecPort refreshTokenCodec;
    private final Clock clock;

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokens
                .findByTokenHash(refreshTokenCodec.hash(rawRefreshToken))
                .ifPresent(token -> refreshTokens.revokeIfActive(token.getId(), clock.instant()));
    }
}
