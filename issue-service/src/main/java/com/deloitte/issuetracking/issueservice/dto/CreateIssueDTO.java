package com.deloitte.issuetracking.issueservice.dto;

import com.deloitte.issuetracking.issueservice.enums.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateIssueDTO(
		@NotBlank(message = "Summary is required") 
		String summary,

        String description,

        @NotNull(message = "Project ID is required") 
		Integer project,
        
		Integer assignee,

        @NotNull(message = "Created-by user ID is required") 
		Integer createdBy,

        @NotNull(message = "Priority is required (LOW, MEDIUM, HIGH, or CRITICAL)") 
		Priority priority,

        Status status,

        @NotNull(message = "Issue type is required (BUG, FEATURE, TASK, or STORY)") 
		IssueType type,

        String sprint,
        Integer storyPoint,
        String tags) {
}