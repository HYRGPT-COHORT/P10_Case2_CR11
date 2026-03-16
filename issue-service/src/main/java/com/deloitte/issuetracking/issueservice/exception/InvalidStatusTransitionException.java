package com.deloitte.issuetracking.issueservice.exception;

import com.deloitte.issuetracking.issueservice.enums.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class InvalidStatusTransitionException extends RuntimeException {

    private final Status fromStatus;
    private final Status toStatus;

    public InvalidStatusTransitionException(Status fromStatus, Status toStatus) {
        super(String.format(
                "Invalid status transition from '%s' to '%s'", fromStatus, toStatus));
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
    }

    public Status getFromStatus() {
        return fromStatus;
    }

    public Status getToStatus() {
        return toStatus;
    }
}