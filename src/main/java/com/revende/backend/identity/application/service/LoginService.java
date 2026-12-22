package com.revende.backend.identity.application.service;

import com.revende.backend.identity.application.InvalidCredentialsException;
import com.revende.backend.identity.application.TooManyLoginAttemptsException;
import com.revende.backend.identity.application.port.AuthenticatedUser;
import com.revende.backend.identity.application.port.LoginAttemptsPort;
import com.revende.backend.identity.application.port.LoginCommand;
import com.revende.backend.identity.application.port.LoginUseCase;
import com.revende.backend.identity.application.port.PasswordHasherPort;
import com.revende.backend.identity.application.port.UserRepositoryPort;
import com.revende.backend.identity.entity.User;
import com.revende.backend.identity.model.AccountStatus;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoginService implements LoginUseCase {

    private static final String HASH_DESCARTAVEL =
            "{bcrypt}$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    private final UserRepositoryPort users;
    private final PasswordHasherPort passwordHasher;
    private final SessionIssuer sessionIssuer;
    private final LoginAttemptsPort attempts;

    @Override
    // Senha errada não desfaz a transação: é nela que a falha fica gravada. Sem isto, o
    // rollback apagaria a contagem e o limite de tentativas nunca chegaria a bloquear.
    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public AuthenticatedUser login(LoginCommand command) {
        String email = EmailNormalizer.normalize(command.email());
        // Chave por e-mail e origem juntos: só por e-mail, qualquer um trancaria a conta de
        // outra pessoa errando a senha dela de propósito.
        String chave = email + "|" + command.origin();

        // Antes de conferir a senha: bloqueado, nem a senha certa entra — senão o bloqueio
        // só atrasaria quem adivinha, sem impedir.
        Optional<Duration> bloqueio = attempts.blockedFor(chave);
        if (bloqueio.isPresent()) {
            throw new TooManyLoginAttemptsException(bloqueio.get());
        }

        Optional<User> encontrado = users.findByEmail(email);

        boolean senhaConfere = passwordHasher.matches(
                command.rawPassword(), encontrado.map(User::getPasswordHash).orElse(HASH_DESCARTAVEL));

        User user = encontrado.orElse(null);
        if (user == null || !senhaConfere || user.getStatus() != AccountStatus.ACTIVE) {
            // E-mail sem conta conta igual: tratar diferente revelaria quais e-mails existem.
            attempts.recordFailure(chave);
            throw new InvalidCredentialsException();
        }

        attempts.clear(chave);
        return sessionIssuer.issueFor(user, command.rememberMe());
    }
}
