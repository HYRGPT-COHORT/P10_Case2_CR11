package com.deloitte.issuetracking.projectservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MessageResponseDTO(String message) {
}
