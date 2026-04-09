package com.epam.rd.autocode.assessment.appliances.config;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class PasswordValidator {

    private static final Pattern STRONG_PASSWORD =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).{8,}$");

    public boolean isValid(String password) {
        return STRONG_PASSWORD.matcher(password).matches();
    }
}
