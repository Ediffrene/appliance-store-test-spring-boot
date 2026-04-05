package com.epam.rd.autocode.assessment.appliances.exception;

public class PermissionDenied extends RuntimeException {
    public PermissionDenied(String message) {
        super(message);
    }
}
