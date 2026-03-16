package com.deloitte.issuetracking.userservice.controller;

import com.deloitte.issuetracking.userservice.dto.*;
import com.deloitte.issuetracking.userservice.exception.*;
import com.deloitte.issuetracking.userservice.service.*;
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
// simplified URI creation used below

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Service", description = "Endpoints for user management")
public class UserController {

        private static final Logger log = LoggerFactory.getLogger(UserController.class);
        private final UserService userService;

        /**
         * GET /api/users
         * Returns all registered users.
         */
        @GetMapping
        @Operation(summary = "Get all users")
        public ResponseEntity<List<UserDTO>> getAllUsers() {
                log.info("GET /api/users");
                List<UserDTO> users = userService.getAllUsers();
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(users);
        }

       
        /**
         * POST /api/users/login — Authenticate user.
         */
        @PostMapping("/login")
        @Operation(summary = "Login user")
        public ResponseEntity<UserMessageResponseDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
                log.info("POST /api/users/login for email: {}", loginDTO.email());
                UserDTO user = userService.login(loginDTO).orElseThrow(InvalidCredentialsException::new);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(new UserMessageResponseDTO(
                                                "Login successful",
                                                user));
        }
        
        /**
         * POST /api/users — Sign up / create new user.
         * Returns 201 Created with Location header pointing to the new resource.
         */
        @PostMapping
        @Operation(summary = "Sign up a new user")
        public ResponseEntity<UserMessageResponseDTO> signUp(@Valid @RequestBody SignUpDTO signUpDTO) {
                log.info("POST /api/users — sign up request for email: {}", signUpDTO.email());
                UserDTO created = userService.signUp(signUpDTO).orElseThrow();

                URI location = URI.create("/api/users/" + created.userId());

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .header(HttpHeaders.LOCATION, location.toString())
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(new UserMessageResponseDTO(
                                                "Your account is created successfully",
                                                created));
        }

        /**
         * GET /api/users/{userId}
         */
        @GetMapping("/{userId}")
        @Operation(summary = "Get user by ID")
        public ResponseEntity<UserDTO> getUserById(@PathVariable Integer userId) {
                log.info("GET /api/users/{}", userId);
                UserDTO user = userService.getUserById(userId)
                                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(user);
        }

        /**
         * GET /api/users/{userId}/issues
         * Returns all issues assigned to the given user by calling issue-service
         * via RestTemplate (inter-service communication).
         */
        @GetMapping("/{userId}/issues")
        @Operation(summary = "Get all issues assigned to a user by user ID — inter-service")
        public ResponseEntity<List<IssueViewDTO>> getIssuesByUserId(@PathVariable Integer userId) {
                log.info("GET /api/users/{}/issues [inter-service]", userId);
                List<IssueViewDTO> issues = userService.getIssuesByUserId(userId);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issues);
        }

        /**
         * GET /api/users/email/{email}/issues
         * Resolves email to a userId, then fetches assigned issues from
         * issue-service
         * via RestTemplate (inter-service communication).
         */
        @GetMapping("/email/{email}/issues")
        @Operation(summary = "Get all issues assigned to a user by email — inter-service")
        public ResponseEntity<List<IssueViewDTO>> getIssuesByEmail(@PathVariable String email) {
                log.info("GET /api/users/email/{}/issues [inter-service]", email);
                List<IssueViewDTO> issues = userService.getIssuesByEmail(email);
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(issues);
        }
}
