package com.deloitte.issuetracking.issueservice.dto;

import com.deloitte.issuetracking.issueservice.enums.*;

/**
 * Request body for updating an existing issue (PUT /api/issues/{id}).
 * All fields are nullable.
 */

public record UpdateIssueDTO(
		 String summary,

         String description,

         Integer assignee,

         Priority priority,

         Status status,

         IssueType type,

         String sprint,

         Integer storyPoint,

         String tags) {

}