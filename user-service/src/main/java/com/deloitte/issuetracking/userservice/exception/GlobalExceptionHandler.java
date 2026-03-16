package com.deloitte.issuetracking.userservice.exception;

import com.deloitte.issuetracking.userservice.dto.*;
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

        // 404 User / resource not found by id, name, etc.

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(ResourceNotFoundException ex) {

                log.error("ResourceNotFoundException: {} '{}' not found by {}: {}",
                                ex.getResourceName(), ex.getFieldValue(), ex.getFieldName(), ex.getMessage());

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.NOT_FOUND));

        }

        // 409 Duplicate email or other unique constraint violation.

        @ExceptionHandler(DuplicateResourceException.class)
        public ResponseEntity<ErrorResponseDTO> handleDuplicateResource(DuplicateResourceException ex) {

                log.warn("DuplicateResourceException: {} already exists with {} = {}",
                                ex.getResourceName(), ex.getFieldName(), ex.getFieldValue());

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.CONFLICT));

        }

        // 401 Wrong email or password during login.

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ErrorResponseDTO> handleInvalidCredentials(InvalidCredentialsException ex) {

                log.warn("InvalidCredentialsException: {}", ex.getMessage());

                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.UNAUTHORIZED));

        }

        // 400 Business-level input validation failure (missing field, bad role, etc.).

        @ExceptionHandler(InvalidInputException.class)

        public ResponseEntity<ErrorResponseDTO> handleInvalidInput(InvalidInputException ex) {

                log.warn("InvalidInputException on field '{}': {}", ex.getField(), ex.getMessage());

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .body(errorBody(ex.getMessage(), HttpStatus.BAD_REQUEST));

        }

        // 400 Bean Validation failure (@NotBlank, @Email, @NotNull, etc.)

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

        // 400 Fired when Jackson cannot deserialise a request field — most commonly
        // an unrecognised Role value (e.g. a typo in the "role" JSON field).

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponseDTO> handleNotReadable(HttpMessageNotReadableException ex) {

                log.warn("HttpMessageNotReadableException: {}", ex.getMessage());

                // Unwrap cause message from Jackson when available
                String detail = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                // Trim overly verbose Jackson stack detail after the first newline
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

        // 500 Catch-all for any unhandled exceptions.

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