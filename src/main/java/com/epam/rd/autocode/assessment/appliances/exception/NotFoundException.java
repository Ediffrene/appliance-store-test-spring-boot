package com.epam.rd.autocode.assessment.appliances.exception;

public class NotFoundException extends AppException{
    public NotFoundException(String messageKey, Object... args) {
        super(messageKey, args);
    }
}
