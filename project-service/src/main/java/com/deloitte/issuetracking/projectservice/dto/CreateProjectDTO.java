package com.deloitte.issuetracking.projectservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateProjectDTO(
        @NotBlank(message = "Project name is required") String projectName,

        @NotNull(message = "Project owner (user ID) is required") Integer projectOwner,

        @NotNull(message = "Start date is required") LocalDate startDate,

        LocalDate endDate) {
}
