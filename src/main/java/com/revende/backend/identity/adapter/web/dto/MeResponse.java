package com.revende.backend.identity.adapter.web.dto;

import com.revende.backend.identity.entity.User;
import java.time.Instant;

/**
 * A conta de quem está logado. Só a própria pessoa vê esta resposta; dado pessoal novo
 * (CPF, endereço) entra em resposta própria, quando existir.
 */
public record MeResponse(
        Long id,
        String name,
        String publicName,
        String email,
        boolean emailVerified,
        String city,
        String state,
        String pictureUrl,
        Instant memberSince) {

    public static MeResponse from(User user) {
        return new MeResponse(
                user.getId(),
                user.getName(),
                user.publicName(),
                user.getEmail(),
                user.isEmailVerified(),
                user.getCity(),
                user.getState(),
                user.getProfilePictureUrl(),
                user.getCreatedAt());
    }
}
