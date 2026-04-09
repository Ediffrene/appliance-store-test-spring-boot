package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @Loggable
    public void loginSuccess(String username, String roles) {
        log.info("User '{}' logged in successfully with roles: {}", username, roles);
    }

    @Loggable
    public void loginFailed(String username) {
        log.warn("Failed login attempt for user '{}'", username);
    }

    @Loggable
    public void changePassword(String username) {
        log.info("User '{}' changed password", username);
    }
}
