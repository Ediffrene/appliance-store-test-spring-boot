package com.epam.rd.autocode.assessment.appliances.exception;

public class PermissionDenied extends AppException {
    public PermissionDenied(String messageKey, Object... args) {
        super(messageKey, args);
    }
}
