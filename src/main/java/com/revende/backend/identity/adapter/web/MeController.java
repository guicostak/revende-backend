package com.revende.backend.identity.adapter.web;

import com.revende.backend.identity.adapter.web.dto.MeResponse;
import com.revende.backend.identity.application.port.GetMyAccountUseCase;
import com.revende.backend.identity.application.port.RequestEmailConfirmationUseCase;
import com.revende.backend.shared.security.AuthenticatedPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** A conta de quem está logado. Toda rota exige token. */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final GetMyAccountUseCase getMyAccount;
    private final RequestEmailConfirmationUseCase requestEmailConfirmation;

    @GetMapping
    public MeResponse me(@AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return MeResponse.from(getMyAccount.get(principal.userId()));
    }

    /** 204 também quando o e-mail já está confirmado: não há o que reenviar. */
    @PostMapping("/email-confirmation")
    public ResponseEntity<Void> requestEmailConfirmation(@AuthenticationPrincipal AuthenticatedPrincipal principal) {
        requestEmailConfirmation.requestNew(principal.userId());
        return ResponseEntity.noContent().build();
    }
}
