package com.deloitte.issuetracking.issueservice.service;

import com.deloitte.issuetracking.issueservice.dto.*;


import java.util.List;
import java.util.Optional;

public interface IssueService {

    /**
     * Create and persist a new issue. Returns the persisted {@link IssueDTO} with
     * the assigned id.
     */
    Optional<IssueDTO> createIssue(CreateIssueDTO dto);

    List<IssueDTO> getAllIssues();

    Optional<IssueDTO> getIssueById(Integer id);

    /** Partial update null fields in {@code dto} are left unchanged. */
    Optional<IssueDTO> updateIssue(Integer id, UpdateIssueDTO dto);

    List<IssueDTO> getIssuesByProject(Integer projectId);
    
    List<IssueDTO> getIssuesByProjectName(String ProjectName);

    List<IssueDTO> getIssuesByOwner(Integer ownerId);

    List<IssueDTO> getIssuesByAssignee(Integer assigneeId);

    /**
     * Deletes all issues that belong to the given project.
     * Intended to be called by project-service on project deletion (cascade).
     */
    void deleteIssuesByProject(Integer projectId);
}
