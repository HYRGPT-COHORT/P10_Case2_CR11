package com.deloitte.issuetracking.userservice.dto;

import com.deloitte.issuetracking.userservice.enums.*;

public record UserDTO(
                Integer userId,
                String name,
                String email,
                String profileImage,
                Role role) {
}
