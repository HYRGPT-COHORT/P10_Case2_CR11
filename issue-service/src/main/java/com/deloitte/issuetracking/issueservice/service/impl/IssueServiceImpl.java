package com.deloitte.issuetracking.issueservice.service.impl;

import com.deloitte.issuetracking.issueservice.dto.*;
import com.deloitte.issuetracking.issueservice.enums.*;
import com.deloitte.issuetracking.issueservice.exception.*;
import com.deloitte.issuetracking.issueservice.feign.ProjectServiceClient;
import com.deloitte.issuetracking.issueservice.model.*;
import com.deloitte.issuetracking.issueservice.repository.*;
import com.deloitte.issuetracking.issueservice.service.IssueService;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IssueServiceImpl implements IssueService {

    private static final Logger log = LoggerFactory.getLogger(IssueServiceImpl.class);

    private final IssueRepository issueRepository;
    private final ProjectServiceClient projectServiceClient; 

    /**
     * Allowed forward-only status transitions.
     * CLOSED is terminal no transitions out of it are permitted.
     */
    private static final Map<Status, Set<Status>> ALLOWED_TRANSITIONS = Map.of(
            Status.OPEN, EnumSet.of(Status.IN_PROGRESS),
            Status.IN_PROGRESS, EnumSet.of(Status.RESOLVED),
            Status.RESOLVED, EnumSet.of(Status.CLOSED),
            Status.CLOSED, EnumSet.noneOf(Status.class));

    @Override
    public Optional<IssueDTO> createIssue(CreateIssueDTO dto) {
        log.info("Creating issue '{}' for project id: {}", dto.summary(), dto.project());

        // InvalidInputException validate required fields
        if (dto.summary() == null || dto.summary().isBlank()) {
            throw new InvalidInputException("summary", "must not be blank");
        }
        if (dto.project() == null) {
            throw new InvalidInputException("project", "project id must not be null");
        }
        if (dto.priority() == null) {
            throw new InvalidInputException("priority", "must be LOW, MEDIUM, HIGH, or CRITICAL");
        }
        if (dto.type() == null) {
            throw new InvalidInputException("type", "must be BUG, FEATURE, TASK, or STORY");
        }

        Issue issue = Issue.builder()
                .summary(dto.summary())
                .description(dto.description())
                .project(dto.project())
                .assignee(dto.assignee())
                .createdBy(dto.createdBy())
                .createdOn(LocalDate.now())
                .lastUpdated(LocalDate.now())
                .priority(dto.priority())
                .status(java.util.Optional.ofNullable(dto.status()).orElse(Status.OPEN))
                .type(dto.type())
                .sprint(dto.sprint())
                .storyPoint(dto.storyPoint())
                .tags(dto.tags())
                .build();

        Issue saved = issueRepository.save(issue);
        log.info("Issue created with id: {}", saved.getId());
        return Optional.of(mapToDTO(saved));
    }

    @Override
    public List<IssueDTO> getAllIssues() {
        log.info("Fetching all issues");
        return issueRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<IssueDTO> getIssueById(Integer id) {
        log.info("Fetching issue by id: {}", id);
        return issueRepository.findById(id).map(this::mapToDTO);
    }

    @Override
    public Optional<IssueDTO> updateIssue(Integer id, UpdateIssueDTO dto) {
        log.info("Updating issue id: {}", id);

        Optional<Issue> found = issueRepository.findById(id);
        if (found.isEmpty()) {
            log.warn("Issue not found for update, id: {}", id);
            return Optional.empty();
        }
        Issue issue = found.get();

        // InvalidStatusTransitionException enforce status flow rules
        if (dto.status() != null && !dto.status().equals(issue.getStatus())) {
            Set<Status> allowed = ALLOWED_TRANSITIONS.getOrDefault(
                    issue.getStatus(), EnumSet.noneOf(Status.class));
            if (!allowed.contains(dto.status())) {
                log.warn("Illegal status transition {} â†’ {} for issue id: {}",
                        issue.getStatus(), dto.status(), id);
                throw new InvalidStatusTransitionException(issue.getStatus(), dto.status());
            }
        }

        // IssueAssignmentException cannot reassign a CLOSED issue
        if (dto.assignee() != null && issue.getStatus() == Status.CLOSED) {
            log.warn("Attempt to reassign closed issue id: {} to user: {}", id, dto.assignee());
            throw new IssueAssignmentException(id, dto.assignee(),
                    "issue is already CLOSED and cannot be reassigned");
        }

        // Patch only non-null fields via Optional
        Optional.ofNullable(dto.summary()).ifPresent(issue::setSummary);
        Optional.ofNullable(dto.description()).ifPresent(issue::setDescription);
        Optional.ofNullable(dto.assignee()).ifPresent(issue::setAssignee);
        Optional.ofNullable(dto.priority()).ifPresent(issue::setPriority);
        Optional.ofNullable(dto.status()).ifPresent(issue::setStatus);
        Optional.ofNullable(dto.type()).ifPresent(issue::setType);
        Optional.ofNullable(dto.sprint()).ifPresent(issue::setSprint);
        Optional.ofNullable(dto.storyPoint()).ifPresent(issue::setStoryPoint);
        Optional.ofNullable(dto.tags()).ifPresent(issue::setTags);
        issue.setLastUpdated(LocalDate.now());

        Issue updated = issueRepository.save(issue);
        log.info("Issue updated successfully, id: {}", updated.getId());
        return Optional.of(mapToDTO(updated));
    }

    @Override
    public List<IssueDTO> getIssuesByProject(Integer projectId) {
        log.info("Fetching issues for project id: {}", projectId);
        return issueRepository.findByProject(projectId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<IssueDTO> getIssuesByProjectName(String projectName) {
        log.info("Fetching issues for project name: '{}'", projectName);
        Integer projectId = resolveProjectId(projectName);
        return getIssuesByProject(projectId);
    }
    
    @Override
    public List<IssueDTO> getIssuesByOwner(Integer ownerId) {
        log.info("Fetching issues created by owner id: {}", ownerId);
        return issueRepository.findByCreatedBy(ownerId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<IssueDTO> getIssuesByAssignee(Integer assigneeId) {
        log.info("Fetching issues assigned to user id: {}", assigneeId);
        return issueRepository.findByAssignee(assigneeId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteIssuesByProject(Integer projectId) {
        log.info("Cascade-deleting all issues for project id: {}", projectId);
        issueRepository.deleteByProject(projectId);
        log.info("All issues deleted for project id: {}", projectId);
    }

    private IssueDTO mapToDTO(Issue i) {
        return new IssueDTO(
                i.getId(), i.getSummary(), i.getDescription(),
                i.getProject(), i.getAssignee(), i.getCreatedBy(),
                i.getCreatedOn(), i.getLastUpdated(),
                i.getPriority(), i.getStatus(), i.getType(),
                i.getSprint(), i.getStoryPoint(), i.getTags());
    }
    
    private Integer resolveProjectId(String projectName) {
        try {
            ProjectSummary project = projectServiceClient.getProjectByName(projectName);
            if (project.id() == null) {
                throw new InvalidInputException("projectName",
                        "project-service returned a project without an id");
            }
            return project.id();
        } catch (FeignException.NotFound ex) {
            log.warn("Project not found for name: '{}'", projectName);
            throw new ResourceNotFoundException("Project", "projectName", projectName);
        }
    }
}


