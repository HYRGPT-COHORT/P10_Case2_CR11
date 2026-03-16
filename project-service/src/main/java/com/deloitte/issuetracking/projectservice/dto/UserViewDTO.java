package com.deloitte.issuetracking.projectservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserViewDTO(
        Integer userId,
        String name,
        String email,
        String profileImage,
        String role) {
}
