package com.revende.backend.shared.web;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.revende.backend.catalog.application.CategoriaNaoEncontradaException;
import com.revende.backend.catalog.application.EventNotFoundException;
import com.revende.backend.catalog.application.ParceiroNaoEncontradoException;
import com.revende.backend.catalog.application.TiposDeIngressoRepetidosException;
import com.revende.backend.identity.application.AccountNotFoundException;
import com.revende.backend.identity.application.EmailAlreadyRegisteredException;
import com.revende.backend.identity.application.EmailConfirmationCooldownException;
import com.revende.backend.identity.application.InvalidCredentialsException;
import com.revende.backend.identity.application.InvalidEmailConfirmationTokenException;
import com.revende.backend.identity.application.InvalidPasswordResetTokenException;
import com.revende.backend.identity.application.InvalidRefreshTokenException;
import com.revende.backend.identity.application.TooManyLoginAttemptsException;
import com.revende.backend.marketplace.application.EventAlreadyStartedException;
import com.revende.backend.marketplace.application.EventoSemRevendaException;
import com.revende.backend.marketplace.application.ListingEventNotFoundException;
import com.revende.backend.marketplace.application.ListingNotFoundException;
import com.revende.backend.marketplace.application.TipoDeIngressoInvalidoException;
import com.revende.backend.marketplace.model.ListingNotActiveException;
import com.revende.backend.marketplace.model.NotListingOwnerException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            fields.merge(error.getField(), error.getDefaultMessage(), (primeira, segunda) -> primeira);
        }
        return ResponseEntity.badRequest()
                .body(ErrorResponse.ofValidation(
                        HttpStatus.BAD_REQUEST.value(), "Alguns campos estão inválidos.", fields));
    }

    // Mesmo formato do erro de validação, para o formulário marcar o campo.
    @ExceptionHandler(CategoriaNaoEncontradaException.class)
    public ResponseEntity<ErrorResponse> handleCategoriaNaoEncontrada(CategoriaNaoEncontradaException exception) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.ofValidation(
                        HttpStatus.BAD_REQUEST.value(),
                        "Alguns campos estão inválidos.",
                        Map.of("categoria", exception.getMessage())));
    }

    @ExceptionHandler(TiposDeIngressoRepetidosException.class)
    public ResponseEntity<ErrorResponse> handleTiposRepetidos(TiposDeIngressoRepetidosException exception) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.ofValidation(
                        HttpStatus.BAD_REQUEST.value(),
                        "Alguns campos estão inválidos.",
                        Map.of("tiposDeIngresso", exception.getMessage())));
    }

    // Tipo de outro evento ou que não existe: erro no campo, como o de categoria fora da lista.
    @ExceptionHandler(TipoDeIngressoInvalidoException.class)
    public ResponseEntity<ErrorResponse> handleTipoDeIngressoInvalido(TipoDeIngressoInvalidoException exception) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.ofValidation(
                        HttpStatus.BAD_REQUEST.value(),
                        "Alguns campos estão inválidos.",
                        Map.of("tipoDeIngressoId", exception.getMessage())));
    }

    @ExceptionHandler(ParceiroNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleParceiroNaoEncontrado(ParceiroNaoEncontradoException exception) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.ofValidation(
                        HttpStatus.BAD_REQUEST.value(),
                        "Alguns campos estão inválidos.",
                        Map.of("parceiro", exception.getMessage())));
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<ErrorResponse> handleEmailTaken(EmailAlreadyRegisteredException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(HttpStatus.CONFLICT.value(), exception.getMessage()));
    }

    @ExceptionHandler({
        InvalidCredentialsException.class,
        InvalidRefreshTokenException.class,
        AccountNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleUnauthenticated(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of(HttpStatus.UNAUTHORIZED.value(), exception.getMessage()));
    }

    // Retry-After diz ao cliente quando tentar de novo; a mensagem diz à pessoa.
    @ExceptionHandler(TooManyLoginAttemptsException.class)
    public ResponseEntity<ErrorResponse> handleTooManyAttempts(TooManyLoginAttemptsException exception) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(
                        HttpHeaders.RETRY_AFTER,
                        String.valueOf(Math.max(1, exception.getRetryAfter().toSeconds())))
                .body(ErrorResponse.of(HttpStatus.TOO_MANY_REQUESTS.value(), exception.getMessage()));
    }

    @ExceptionHandler(EmailConfirmationCooldownException.class)
    public ResponseEntity<ErrorResponse> handleEmailCooldown(EmailConfirmationCooldownException exception) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(
                        HttpHeaders.RETRY_AFTER,
                        String.valueOf(Math.max(1, exception.getRetryAfter().toSeconds())))
                .body(ErrorResponse.of(HttpStatus.TOO_MANY_REQUESTS.value(), exception.getMessage()));
    }

    // 400, não 401: quem chama não está autenticando, está usando um link que não serve mais.
    @ExceptionHandler({InvalidPasswordResetTokenException.class, InvalidEmailConfirmationTokenException.class})
    public ResponseEntity<ErrorResponse> handleInvalidResetToken(RuntimeException exception) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(HttpStatus.BAD_REQUEST.value(), exception.getMessage()));
    }

    @ExceptionHandler({EventNotFoundException.class, ListingNotFoundException.class, ListingEventNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(HttpStatus.NOT_FOUND.value(), exception.getMessage()));
    }

    @ExceptionHandler(NotListingOwnerException.class)
    public ResponseEntity<ErrorResponse> handleNotOwner(NotListingOwnerException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.of(HttpStatus.FORBIDDEN.value(), exception.getMessage()));
    }

    @ExceptionHandler({
        ListingNotActiveException.class,
        EventAlreadyStartedException.class,
        EventoSemRevendaException.class
    })
    public ResponseEntity<ErrorResponse> handleStateConflict(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(HttpStatus.CONFLICT.value(), exception.getMessage()));
    }

    // `/api/events/abc`: sem isto, o id que não é número virava 500.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST.value(), "Valor inválido para '" + exception.getName() + "'."));
    }

    // Corpo ilegível ou enum desconhecido. Para enum, a resposta diz o que é aceito.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException exception) {
        String message = "Não foi possível ler os dados enviados.";
        if (exception.getCause() instanceof InvalidFormatException format
                && format.getTargetType() != null
                && format.getTargetType().isEnum()) {
            message = "Valor inválido. Aceitos: "
                    + String.join(
                            ", ",
                            Arrays.stream(format.getTargetType().getEnumConstants())
                                    .map(Object::toString)
                                    .toList())
                    + ".";
        }
        return ResponseEntity.badRequest().body(ErrorResponse.of(HttpStatus.BAD_REQUEST.value(), message));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(HttpStatus.CONFLICT.value(), "Já existe uma conta com este e-mail."));
    }
}
