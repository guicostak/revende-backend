package com.revende.backend.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Limite em bytes UTF-8, não em caracteres. Existe para a senha: o BCrypt só lê os
 * primeiros 72 bytes e ignora o resto em silêncio. Com `@Size(max = 72)`, uma senha de
 * 40 letras acentuadas (80 bytes) passava, e qualquer final diferente entrava na conta.
 * Nulo passa: obrigatoriedade é com `@NotBlank`.
 */
@Documented
@Constraint(validatedBy = MaxUtf8BytesValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxUtf8Bytes {

    int value();

    String message() default "Texto longo demais.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
