package com.deloitte.issuetracking.userservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserMessageResponseDTO(
        String message,
        UserDTO user) {
}