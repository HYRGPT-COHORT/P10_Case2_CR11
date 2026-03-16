package com.deloitte.issuetracking.userservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a user provides an incorrect email/password combination during login.
 * Maps to HTTP 401 Unauthorized.
 */

@ResponseStatus(HttpStatus.UNAUTHORIZED)

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }

    public InvalidCredentialsException(String message) {
        super(message);
    }
}