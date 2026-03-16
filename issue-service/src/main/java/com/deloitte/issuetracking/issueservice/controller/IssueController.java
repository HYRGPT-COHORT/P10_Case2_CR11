package com.deloitte.issuetracking.issueservice.controller;

import com.deloitte.issuetracking.issueservice.dto.*;
import com.deloitte.issuetracking.issueservice.exception.*;
import com.deloitte.issuetracking.issueservice.repository.IssueRepository;
import com.deloitte.issuetracking.issueservice.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
@Tag(name = "Issue Service", description = "Endpoints for issue management")
public class IssueController {

    private final IssueRepository issueRepository;

        private static final Logger log = LoggerFactory.getLogger(IssueController.class);

        private final IssueService issueService;

        /** GET /api/issues */
        @GetMapping
        @Operation(summary = "Get all issues")
        public ResponseEntity<List<IssueDTO>> getAllIssues() {
                log.info("GET /api/issues");
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issueService.getAllIssues());
        }

        /** POST /api/issues 201 + Location header */
        @PostMapping
        @Operation(summary = "Create a new issue")
        public ResponseEntity<IssueDTO> createIssue(@Valid @RequestBody CreateIssueDTO dto) {
                log.info("POST /api/issues summary: '{}'", dto.summary());
                IssueDTO created = issueService.createIssue(dto).orElseThrow();

                URI location = URI.create("/api/issues/" + created.id());

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .header(HttpHeaders.LOCATION, location.toString())
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(created);
        }

        /** GET /api/issues/{id} */
        @GetMapping("/{id}")
        @Operation(summary = "Get issue by ID")
        public ResponseEntity<IssueDTO> getIssueById(@PathVariable Integer id) {
                log.info("GET /api/issues/{}", id);
                IssueDTO issue = issueService.getIssueById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", id));
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issue);
        }

        /** PUT /api/issues/{id} */
        @PutMapping("/{id}")
        @Operation(summary = "Update issue by ID")
        public ResponseEntity<IssueDTO> updateIssue(@PathVariable Integer id,
                        @RequestBody UpdateIssueDTO dto) {
                log.info("PUT /api/issues/{}", id);
                IssueDTO updated = issueService.updateIssue(id, dto)
                                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", id));
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(updated);
        }

        /** GET /api/issues/project/{projectId} using inter-service communication*/
        @GetMapping("/project/{projectId}")
        @Operation(summary = "Get issues by project ID using inter-service communication")
        public ResponseEntity<List<IssueDTO>> getIssuesByProject(@PathVariable Integer projectId) {
                log.info("GET /api/issues/project/{} [inter-service]", projectId);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issueService.getIssuesByProject(projectId));
        }

        /** GET /api/issues/project/name/{projectName} — inter-service */
        @GetMapping("/project/name/{projectName}")
        @Operation(summary = "Get issues by project name — inter-service")
        public ResponseEntity<List<IssueDTO>> getIssuesByProjectName(@PathVariable String projectName) {
                log.info("GET /api/issues/project/name/{} [inter-service]", projectName);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issueService.getIssuesByProjectName(projectName));
        }

        /** GET /api/issues/owner/{ownerId} using inter-service communication */
        @GetMapping("/owner/{ownerId}")
        @Operation(summary = "Get issues by owner ID using inter-service communication")
        public ResponseEntity<List<IssueDTO>> getIssuesByOwner(@PathVariable Integer ownerId) {
                log.info("GET /api/issues/owner/{} [inter-service]", ownerId);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issueService.getIssuesByOwner(ownerId));
        }

        /** GET /api/issues/assignee/{assigneeId} using inter-service communication */
        @GetMapping("/assignee/{assigneeId}")
        @Operation(summary = "Get issues by assignee ID using inter-service communication")
        public ResponseEntity<List<IssueDTO>> getIssuesByAssignee(@PathVariable Integer assigneeId) {
                log.info("GET /api/issues/assignee/{} [inter-service]", assigneeId);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issueService.getIssuesByAssignee(assigneeId));
        }

        /**
         * DELETE /api/issues/project/{projectId}
         * Called by project-service when a project is deleted to cascade-remove all its
         * issues.
         * Returns 204 No Content on success.
         */
        @DeleteMapping("/project/{projectId}")
        @Operation(summary = "Delete all issues for a project using inter-service communication cascade")
        public ResponseEntity<Void> deleteIssuesByProject(@PathVariable Integer projectId) {
                log.info("DELETE /api/issues/project/{} [inter-service cascade delete]", projectId);
                issueService.deleteIssuesByProject(projectId);
                return ResponseEntity.noContent().build();
        }
}