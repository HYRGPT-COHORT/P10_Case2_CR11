package com.deloitte.issuetracking.issueservice.feign;

import com.deloitte.issuetracking.issueservice.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for inter-service communication with project-service.
 * Used to resolve a project name into its numeric identifier before
 * delegating to repository-backed lookups.
 */
@FeignClient(name = "project-service")
public interface ProjectServiceClient {

    @GetMapping("/api/projects/name/{projectName}")
    ProjectSummary getProjectByName(@PathVariable("projectName") String projectName);
}
