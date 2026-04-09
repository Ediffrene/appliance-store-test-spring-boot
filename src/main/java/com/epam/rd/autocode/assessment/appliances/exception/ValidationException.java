package com.epam.rd.autocode.assessment.appliances.exception;

public class ValidationException extends AppException {
    public ValidationException(String messageKey, Object... args) {
        super(messageKey, args);
    }
}
