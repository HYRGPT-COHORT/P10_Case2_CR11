package com.deloitte.issuetracking.issueservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Projection of project-service response containing id and name only. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectSummary(Integer id, String projectName) {
}