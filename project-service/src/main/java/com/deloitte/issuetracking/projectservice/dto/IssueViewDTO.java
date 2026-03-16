package com.deloitte.issuetracking.projectservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IssueViewDTO(
        Integer id,
        String summary,
        String description,
        Integer project,
        Integer assignee,
        Integer createdBy,
        LocalDate createdOn,
        LocalDate lastUpdated,
        String priority,
        String status,
        String type,
        String sprint,
        Integer storyPoint,
        String tags) {
}
