package com.deloitte.issuetracking.issueservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when an issue cannot be assigned to the given user.
 * Example: assignee user does not exist, or a CLOSED issue is being reassigned.
 * Maps to HTTP 400 Bad Request.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class IssueAssignmentException extends RuntimeException {

    private final Integer issueId;
    private final Integer assigneeId;

    public IssueAssignmentException(Integer issueId, Integer assigneeId, String reason) {
        super(String.format(
                "Cannot assign issue '%d' to user '%d': %s", issueId, assigneeId, reason));
        this.issueId    = issueId;
        this.assigneeId = assigneeId;
    }

    public Integer getIssueId()    { return issueId; }
    public Integer getAssigneeId() { return assigneeId; }
}
