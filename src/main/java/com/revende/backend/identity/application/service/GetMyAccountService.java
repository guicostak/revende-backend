package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.AccountNotFoundException;
import com.revende.backend.identity.application.port.GetMyAccountUseCase;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetMyAccountService implements GetMyAccountUseCase {

    private final UserRepositoryPort users;

    @Override
    @Transactional(readOnly = true)
    public User get(Long userId) {
        return users.findById(userId).orElseThrow(AccountNotFoundException::new);
    }
}
