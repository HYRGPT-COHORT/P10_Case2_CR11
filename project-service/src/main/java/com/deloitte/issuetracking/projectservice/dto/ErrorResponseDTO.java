package com.deloitte.issuetracking.projectservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(
        String timestamp,
        int status,
        String error,
        String message,
        Map<String, String> errors) {
}
