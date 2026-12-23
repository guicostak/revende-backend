package com.revende.backend.identity.adapter.web;

import com.revende.backend.identity.adapter.web.dto.AuthResponse;
import com.revende.backend.identity.adapter.web.dto.ConfirmEmailRequest;
import com.revende.backend.identity.adapter.web.dto.ForgotPasswordRequest;
import com.revende.backend.identity.adapter.web.dto.LoginRequest;
import com.revende.backend.identity.adapter.web.dto.RefreshRequest;
import com.revende.backend.identity.adapter.web.dto.RegisterRequest;
import com.revende.backend.identity.adapter.web.dto.ResetPasswordRequest;
import com.revende.backend.identity.application.port.AuthenticatedUser;
import com.revende.backend.identity.application.port.ConfirmEmailUseCase;
import com.revende.backend.identity.application.port.LoginCommand;
import com.revende.backend.identity.application.port.LoginUseCase;
import com.revende.backend.identity.application.port.LogoutUseCase;
import com.revende.backend.identity.application.port.RefreshSessionUseCase;
import com.revende.backend.identity.application.port.RegisterUserCommand;
import com.revende.backend.identity.application.port.RegisterUserUseCase;
import com.revende.backend.identity.application.port.RequestPasswordResetUseCase;
import com.revende.backend.identity.application.port.ResetPasswordCommand;
import com.revende.backend.identity.application.port.ResetPasswordUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterUserUseCase registerUser;
    private final LoginUseCase login;
    private final RefreshSessionUseCase refreshSession;
    private final LogoutUseCase logout;
    private final RequestPasswordResetUseCase requestPasswordReset;
    private final ResetPasswordUseCase resetPassword;
    private final ConfirmEmailUseCase confirmEmail;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthenticatedUser user = registerUser.register(
                new RegisterUserCommand(request.name(), request.email(), request.password(), request.phone()));

        return ResponseEntity.created(URI.create("/api/users/" + user.userId())).body(AuthResponse.from(user));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        return AuthResponse.from(login.login(new LoginCommand(
                request.email(), request.password(), Boolean.TRUE.equals(request.rememberMe()), http.getRemoteAddr())));
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return AuthResponse.from(refreshSession.refresh(request.refreshToken()));
    }

    /** Sempre 204: token desconhecido ou já revogado também deixa a sessão encerrada. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        logout.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    /** Sempre 204: a resposta não pode revelar se o e-mail tem conta. */
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        requestPasswordReset.requestReset(request.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        resetPassword.resetPassword(new ResetPasswordCommand(request.token(), request.password()));
        return ResponseEntity.noContent().build();
    }

    /** Público: o link de confirmação pode ser aberto num aparelho sem sessão. */
    @PostMapping("/confirm-email")
    public ResponseEntity<Void> confirmEmail(@Valid @RequestBody ConfirmEmailRequest request) {
        confirmEmail.confirm(request.token());
        return ResponseEntity.noContent().build();
    }
}
