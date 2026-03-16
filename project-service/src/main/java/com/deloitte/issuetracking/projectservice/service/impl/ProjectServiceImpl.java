package com.deloitte.issuetracking.projectservice.service.impl;

import com.deloitte.issuetracking.projectservice.dto.*;
import com.deloitte.issuetracking.projectservice.exception.*;
import com.deloitte.issuetracking.projectservice.feign.*;
import com.deloitte.issuetracking.projectservice.model.*;
import com.deloitte.issuetracking.projectservice.repository.*;
import com.deloitte.issuetracking.projectservice.service.ProjectService;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final IssueServiceClient issueServiceClient;
    private final UserServiceClient userServiceClient;

    @Override
    public Optional<ProjectDTO> createProject(CreateProjectDTO dto) {
        log.info("Creating project: '{}'", dto.projectName());

        // InvalidInputException — validate required fields
        if (dto.projectName() == null || dto.projectName().isBlank()) {
            throw new InvalidInputException("projectName", "must not be blank");
        }
        if (dto.projectOwner() == null) {
            throw new InvalidInputException("projectOwner", "must not be null");
        }

        // Validate that the project owner exists in user-service (Feign)
        try {
            userServiceClient.getUserById(dto.projectOwner());
        } catch (feign.FeignException.NotFound ex) {
            log.warn("Project creation rejected: owner userId={} not found in user-service",
                    dto.projectOwner());
            throw new ResourceNotFoundException("User", "id", dto.projectOwner());
        }
        if (dto.endDate() != null && dto.startDate() != null
                && dto.endDate().isBefore(dto.startDate())) {
            throw new InvalidInputException("endDate", "must not be before startDate");
        }

        // DuplicateResourceException — project name must be unique
        projectRepository.findByProjectName(dto.projectName()).ifPresent(existing -> {
            log.warn("Duplicate project name: '{}'", dto.projectName());
            throw new DuplicateResourceException("Project", "projectName", dto.projectName());
        });

        Project project = Project.builder()
                .projectName(dto.projectName())
                .projectOwner(dto.projectOwner())
                .startDate(dto.startDate())
                .endDate(dto.endDate())
                .build();

        Project saved = projectRepository.save(project);
        log.info("Project created with id: {}", saved.getId());
        return Optional.of(mapToDTO(saved));
    }

    @Override
    public List<ProjectDTO> getAllProjects() {
        log.info("Fetching all projects");
        return projectRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ProjectDTO> getProjectById(Integer projectId) {
        log.info("Fetching project by id: {}", projectId);
        return projectRepository.findById(projectId).map(this::mapToDTO);
    }

    @Override
    public Optional<ProjectDTO> updateProject(Integer projectId, CreateProjectDTO dto) {
        log.info("Updating project id: {}", projectId);

        Optional<Project> found = projectRepository.findById(projectId);
        if (found.isEmpty()) {
            log.warn("Project not found for update, id: {}", projectId);
            return Optional.empty();
        }
        Project project = found.get();

        // ProjectAccessDeniedException — only the owner may update
        if (dto.projectOwner() != null
                && !dto.projectOwner().equals(project.getProjectOwner())) {
            log.warn("User {} attempted to update project {} owned by {}",
                    dto.projectOwner(), projectId, project.getProjectOwner());
            throw new ProjectAccessDeniedException(projectId, dto.projectOwner());
        }

        // InvalidInputException — date consistency check
        if (dto.endDate() != null && dto.startDate() != null
                && dto.endDate().isBefore(dto.startDate())) {
            throw new InvalidInputException("endDate", "must not be before startDate");
        }

        Optional.ofNullable(dto.projectName()).ifPresent(project::setProjectName);
        Optional.ofNullable(dto.startDate()).ifPresent(project::setStartDate);
        Optional.ofNullable(dto.endDate()).ifPresent(project::setEndDate);

        Project updated = projectRepository.save(project);
        log.info("Project updated, id: {}", updated.getId());
        return Optional.of(mapToDTO(updated));
    }

    @Override
    public void deleteProject(Integer projectId) {
        log.info("Deleting project id: {}", projectId);
        // ResourceNotFoundException
        projectRepository.findById(projectId)
                .ifPresentOrElse(
                        p -> {
                            // Cascade: delete all issues for this project via issue-service (Feign)
                            try {
                                issueServiceClient.deleteIssuesByProjectId(projectId);
                                log.info("Cascade-deleted issues for project id: {}", projectId);
                            } catch (Exception ex) {
                                // Log and continue — issue-service unavailability should not block
                                // the project deletion; orphaned issues are a recoverable state.
                                log.error("Failed to cascade-delete issues for project id: {} — {}",
                                        projectId, ex.getMessage());
                            }
                            projectRepository.delete(p);
                            log.info("Project deleted, id: {}", projectId);
                        },
                        () -> {
                            log.error("Project not found for deletion, id: {}", projectId);
                            throw new ResourceNotFoundException("Project", "id", projectId);
                        });
    }

    @Override
    public List<ProjectDTO> getProjectsByOwner(Integer ownerId) {
        log.info("Fetching projects for owner id: {}", ownerId);
        return projectRepository.findByProjectOwner(ownerId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<IssueViewDTO> getIssuesByProjectName(String projectName) {
        log.info("Inter-service — fetching issues for project name: '{}'", projectName);
        // Resolve project name to id using own repository to avoid circular Feign
        // dependency.
        Project project = projectRepository.findByProjectName(projectName)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "projectName", projectName));
        return issueServiceClient.getIssuesByProjectId(project.getId());
    }

    @Override
    public List<IssueViewDTO> getIssuesByProjectId(Integer projectId) {
        log.info("Inter-service — fetching issues for project id: {}", projectId);
        return issueServiceClient.getIssuesByProjectId(projectId);
    }
    
    @Override
    public Optional<ProjectDTO> getProjectByName(String projectName) {
        log.info("Fetching project by name: '{}'", projectName);
        return projectRepository.findByProjectName(projectName).map(this::mapToDTO);
    }

    private ProjectDTO mapToDTO(Project p) {
        return new ProjectDTO(p.getId(), p.getProjectName(), p.getProjectOwner(),
                p.getStartDate(), p.getEndDate());
    }
}

