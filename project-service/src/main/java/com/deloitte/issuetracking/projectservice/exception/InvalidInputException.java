package com.deloitte.issuetracking.projectservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when the project request payload fails business-level validation.
 * Example: missing project name, end date before start date.
 * Maps to HTTP 400 Bad Request.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidInputException extends RuntimeException {

    private final String field;

    public InvalidInputException(String field, String reason) {
        super(String.format("Invalid value for '%s': %s", field, reason));
        this.field = field;
    }

    public String getField() { return field; }
}