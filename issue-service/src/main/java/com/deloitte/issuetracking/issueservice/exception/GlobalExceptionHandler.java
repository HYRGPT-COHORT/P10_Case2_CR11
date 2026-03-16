package com.deloitte.issuetracking.issueservice.exception;

import com.deloitte.issuetracking.issueservice.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        /**
         * 404 — Issue not found by id.
         */
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(ResourceNotFoundException ex) {
                log.error("ResourceNotFoundException: {} '{}' not found by {}: {}",
                                ex.getResourceName(), ex.getFieldValue(), ex.getFieldName(), ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.NOT_FOUND));
        }

        /**
         * 400 — Request payload failed business validation (blank summary, null
         * priority, etc.).
         */
        @ExceptionHandler(InvalidInputException.class)
        public ResponseEntity<ErrorResponseDTO> handleInvalidInput(InvalidInputException ex) {
                log.warn("InvalidInputException on field '{}': {}", ex.getField(), ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.BAD_REQUEST));
        }

        /**
         * 422 — Illegal status transition (e.g. CLOSED → OPEN).
         */
        @ExceptionHandler(InvalidStatusTransitionException.class)
        public ResponseEntity<ErrorResponseDTO> handleInvalidStatusTransition(
                        InvalidStatusTransitionException ex) {
                log.warn("InvalidStatusTransitionException: {} → {}", ex.getFromStatus(), ex.getToStatus());
                return ResponseEntity
                                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY));
        }

        /**
         * 400 — Issue cannot be assigned to the given user (closed issue, unknown user,
         * etc.).
         */
        @ExceptionHandler(IssueAssignmentException.class)
        public ResponseEntity<ErrorResponseDTO> handleIssueAssignment(IssueAssignmentException ex) {
                log.warn("IssueAssignmentException: issue {} → assignee {}: {}",
                                ex.getIssueId(), ex.getAssigneeId(), ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.BAD_REQUEST));
        }

        /**
         * 400 — Bean Validation failure (@NotBlank, @NotNull, etc.).
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex) {
                java.util.Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors()
                                .stream()
                                .collect(Collectors.toMap(
                                                FieldError::getField,
                                                fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage()
                                                                : "Invalid value",
                                                (existing, replacement) -> existing,
                                                java.util.LinkedHashMap::new));
                log.warn("Validation failed: {}", fieldErrors);
                ErrorResponseDTO body = new ErrorResponseDTO(
                                LocalDateTime.now().toString(),
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                "Validation failed",
                                fieldErrors);
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(body);
        }

        /**
         * 400 — Jackson could not deserialise the request body
         * (e.g. an unrecognised Priority/Status/IssueType enum value).
         */
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponseDTO> handleNotReadable(HttpMessageNotReadableException ex) {
                log.warn("HttpMessageNotReadableException: {}", ex.getMessage());
                String detail = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                if (detail != null && detail.contains("\n")) {
                        detail = detail.substring(0, detail.indexOf('\n')).trim();
                }
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(
                                                detail != null ? detail : "Malformed or unreadable request body",
                                                HttpStatus.BAD_REQUEST));
        }

        /**
         * 500 — Catch-all.
         */
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponseDTO> handleGeneral(Exception ex) {
                log.error("Unhandled exception: {}", ex.getMessage(), ex);
                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR));
        }

        private ErrorResponseDTO errorBody(String message, HttpStatus status) {
                return new ErrorResponseDTO(
                                LocalDateTime.now().toString(),
                                status.value(),
                                status.getReasonPhrase(),
                                message,
                                null);
        }
}
