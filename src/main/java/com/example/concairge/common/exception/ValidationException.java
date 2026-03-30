package com.example.concairge.common.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class ValidationException extends RuntimeException {
    private final String code;
    private final Map<String, String> validationErrors;

    public ValidationException(String code, String message, Map<String, String> validationErrors) {
        super(message);
        this.code = code;
        this.validationErrors = validationErrors;
    }
}
