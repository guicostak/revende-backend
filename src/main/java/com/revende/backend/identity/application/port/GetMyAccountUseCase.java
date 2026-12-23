package com.revende.backend.identity.application.port;

import com.revende.backend.identity.entity.User;

public interface GetMyAccountUseCase {

    User get(Long userId);
}
