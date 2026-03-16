package com.deloitte.issuetracking.userservice.dto;

import com.deloitte.issuetracking.userservice.enums.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignUpDTO(
        @NotBlank(message = "Name is required") 
        String name,

        @NotBlank(message = "Email is required") @Email(message = "Email must be a valid email address") 
        String email,

        @NotBlank(message = "Password is required") @Size(min = 6, message = "Password must be at least 6 characters") 
        String password,

        String profileImage,

        @NotNull(message = "Role is required (\"project owner\" or \"assignee\")") 
        Role role) {
}
