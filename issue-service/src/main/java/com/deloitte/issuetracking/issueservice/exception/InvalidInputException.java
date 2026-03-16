package com.deloitte.issuetracking.issueservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidInputException extends RuntimeException {

    private final String field;

    public InvalidInputException(String field, String reason) {
        super(String.format("Invalid value for '%s': %s", field, reason));
        this.field = field;
    }

    public String getField() { return field; }
}