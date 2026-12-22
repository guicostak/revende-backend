package com.revende.backend.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

public class MaxUtf8BytesValidator implements ConstraintValidator<MaxUtf8Bytes, String> {

    private int limite;

    @Override
    public void initialize(MaxUtf8Bytes anotacao) {
        this.limite = anotacao.value();
    }

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        return valor == null || valor.getBytes(StandardCharsets.UTF_8).length <= limite;
    }
}
