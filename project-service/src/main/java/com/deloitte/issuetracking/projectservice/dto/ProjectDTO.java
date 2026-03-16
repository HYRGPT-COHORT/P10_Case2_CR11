package com.deloitte.issuetracking.projectservice.dto;

import java.time.LocalDate;

//	id is null on create requests (server will assigns it).
public record ProjectDTO(
        Integer id,
        String projectName,
        Integer projectOwner,
        LocalDate startDate,
        LocalDate endDate
) {}
