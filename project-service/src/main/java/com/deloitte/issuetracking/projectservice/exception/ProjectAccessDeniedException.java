package com.deloitte.issuetracking.projectservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a user attempts to modify or delete a project they do not own.
 * Maps to HTTP 403 Forbidden.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class ProjectAccessDeniedException extends RuntimeException {

    private final Integer projectId;
    private final Integer requestingUserId;

    public ProjectAccessDeniedException(Integer projectId, Integer requestingUserId) {
        super(String.format(
                "User '%d' is not authorized to modify project '%d'",
                requestingUserId, projectId));
        this.projectId        = projectId;
        this.requestingUserId = requestingUserId;
    }

    public Integer getProjectId()        { return projectId; }
    public Integer getRequestingUserId() { return requestingUserId; }
}