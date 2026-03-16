package com.deloitte.issuetracking.projectservice.controller;

import com.deloitte.issuetracking.projectservice.dto.*;
import com.deloitte.issuetracking.projectservice.exception.*;
import com.deloitte.issuetracking.projectservice.service.*;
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
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Project Service", description = "Endpoints for project management")

public class ProjectController {

        private static final Logger log = LoggerFactory.getLogger(ProjectController.class);
        private final ProjectService projectService;

        /** GET /api/projects */

        @GetMapping
        @Operation(summary = "Get all projects")
        public ResponseEntity<List<ProjectDTO>> getAllProjects() {
                log.info("GET /api/projects");

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(projectService.getAllProjects());

        }

        /** POST /api/projects 201 + Location header */

        @PostMapping
        @Operation(summary = "Create a new project")
        public ResponseEntity<ProjectDTO> createProject(@Valid @RequestBody CreateProjectDTO dto) {

                log.info("POST /api/projects {}", dto.projectName());

                ProjectDTO created = projectService.createProject(dto).orElseThrow();

                URI location = URI.create("/api/projects/" + created.id());

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .header(HttpHeaders.LOCATION, location.toString())
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(created);

        }

        /** GET /api/projects/{projectId} */

        @GetMapping("/{projectId}")
        @Operation(summary = "Get project by ID")
        public ResponseEntity<ProjectDTO> getProjectById(@PathVariable Integer projectId) {

                log.info("GET /api/projects/{}", projectId);

                ProjectDTO project = projectService.getProjectById(projectId)
                                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(project);

        }
        
        /** GET /api/projects/name/{projectName} */
        @GetMapping("/name/{projectName}")
        @Operation(summary = "Get project by name")
        public ResponseEntity<ProjectDTO> getProjectByName(@PathVariable String projectName) {
                log.info("GET /api/projects/name/{}", projectName);
                ProjectDTO project = projectService.getProjectByName(projectName)
                                .orElseThrow(() -> new ResourceNotFoundException("Project", "projectName",
                                                projectName));
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(project);
        }

        /** PUT /api/projects/{projectId} */

        @PutMapping("/{projectId}")
        @Operation(summary = "Update project by ID")
        public ResponseEntity<ProjectDTO> updateProject(@PathVariable Integer projectId,
                        @Valid @RequestBody CreateProjectDTO dto) {

                log.info("PUT /api/projects/{}", projectId);

                ProjectDTO updated = projectService.updateProject(projectId, dto)
                                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(updated);

        }

        /** DELETE /api/projects/{projectId} — 200 with confirmation message */
        @DeleteMapping("/{projectId}")
        @Operation(summary = "Delete project by ID")
        public ResponseEntity<MessageResponseDTO> deleteProject(@PathVariable Integer projectId) {
                log.info("DELETE /api/projects/{}", projectId);
                projectService.deleteProject(projectId);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(new MessageResponseDTO(
                                                "Project with id " + projectId + " deleted successfully"));
        }

        /** GET /api/projects/owner/{ownerId} */

        @GetMapping("/owner/{ownerId}") 
        @Operation(summary = "Get projects by owner ID")
        public ResponseEntity<List<ProjectDTO>> getProjectsByOwner(@PathVariable Integer ownerId) {

                log.info("GET /api/projects/owner/{}", ownerId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(projectService.getProjectsByOwner(ownerId));

        }

        /** GET /api/projects/{projectId}/issues — inter-service */
        @GetMapping("/{projectId}/issues")
        @Operation(summary = "Get issues within a project — inter-service")
        public ResponseEntity<List<IssueViewDTO>> getIssuesByProjectId(@PathVariable Integer projectId) {
                log.info("GET /api/projects/{}/issues [inter-service]", projectId);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(projectService.getIssuesByProjectId(projectId));
        }

        /** GET /api/projects/projectName/{projectName}/issues — inter-service */
        @GetMapping("/projectName/{projectName}/issues")
        @Operation(summary = "Get issues by project name — inter-service")
        public ResponseEntity<List<IssueViewDTO>> getIssuesByProjectName(@PathVariable String projectName) {
                log.info("GET /api/projects/projectName/{}/issues [inter-service]", projectName);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(projectService.getIssuesByProjectName(projectName));
        }

}