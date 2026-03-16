package com.deloitte.issuetracking.projectservice.service;

import com.deloitte.issuetracking.projectservice.dto.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ProjectService {

    /**
     * Create a new project. Returns the persisted {@link ProjectDTO} with the
     * assigned id.
     */
    Optional<ProjectDTO> createProject(CreateProjectDTO dto);

    List<ProjectDTO> getAllProjects();

    Optional<ProjectDTO> getProjectById(Integer projectId);

    /** Partial update — null fields in {@code dto} are left unchanged. */
    Optional<ProjectDTO> updateProject(Integer projectId, CreateProjectDTO dto);

    void deleteProject(Integer projectId);

    List<ProjectDTO> getProjectsByOwner(Integer ownerId);

    List<IssueViewDTO> getIssuesByProjectId(Integer projectId);

    /** Resolves project name to id then fetches issues from issue-service. */
    List<IssueViewDTO> getIssuesByProjectName(String projectName);
    
    /** Fetch a single project by its unique name. */
    Optional<ProjectDTO> getProjectByName(String projectName);
}
