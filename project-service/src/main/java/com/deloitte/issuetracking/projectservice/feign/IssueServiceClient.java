package com.deloitte.issuetracking.projectservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.issuetracking.projectservice.dto.IssueViewDTO;

import java.util.List;
import java.util.Map;

/**
 * Feign client for inter-service communication with issue-service.
 * GET — Fetch issues belonging to a project (used by GET /api/projects/{id}/issues).
 * DELETE — Cascade-delete all issues when a project is deleted.
 */
@FeignClient(name = "issue-service")
public interface IssueServiceClient {

    @GetMapping("/api/issues/project/{projectId}")
    List<IssueViewDTO> getIssuesByProjectId(@PathVariable Integer projectId);

//    Cascade-delete all issues that belong to the given project.
    @DeleteMapping("/api/issues/project/{projectId}")
    void deleteIssuesByProjectId(@PathVariable Integer projectId);
}
