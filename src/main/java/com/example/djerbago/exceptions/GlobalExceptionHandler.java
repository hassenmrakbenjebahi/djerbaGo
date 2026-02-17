package com.example.djerbago.exceptions;

import com.example.djerbago.DTOs.responses.ApiError;
import com.example.djerbago.DTOs.responses.ApiResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ==================== VALIDATION ERRORS (400) ====================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<ApiError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> ApiError.builder()
                        .field(error.getField())
                        .message(error.getDefaultMessage())
                        .code("INVALID_" + error.getField().toUpperCase())
                        .rejectedValue(error.getRejectedValue())
                        .build())
                .collect(Collectors.toList());

        Map<String, Object> metadata = Map.of(
                "errorType", "VALIDATION_ERROR",
                "statusCode", 400
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Validation failed", errors, metadata));
    }

    // ==================== AUTHENTICATION ERRORS (401) ====================
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        ApiError error = ApiError.builder()
                .code("INVALID_CREDENTIALS")
                .message("Invalid email or password")
                .build();

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Authentication failed", error));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<Void>> handleDisabledAccount(DisabledException ex) {
        ApiError error = ApiError.builder()
                .code("ACCOUNT_DISABLED")
                .message(ex.getMessage())
                .build();

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Account is disabled", error));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(UnauthorizedException ex) {
        ApiError error = ApiError.builder()
                .code("UNAUTHORIZED")
                .message(ex.getMessage())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "AUTHENTICATION_ERROR",
                "statusCode", 401,
                "hint", "Please login to access this resource"
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Authentication required", List.of(error), metadata));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        ApiError error = ApiError.builder()
                .code("INVALID_ARGUMENT")
                .message(ex.getMessage())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "VALIDATION_ERROR",
                "statusCode", 400
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Invalid input", List.of(error), metadata));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalStateException(IllegalStateException ex) {
        ApiError error = ApiError.builder()
                .code("INVALID_STATE")
                .message(ex.getMessage())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "BUSINESS_LOGIC_ERROR",
                "statusCode", 400
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Operation not allowed", List.of(error), metadata));
    }



    // ==================== AUTHORIZATION ERRORS (403) ====================
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        ApiError error = ApiError.builder()
                .code("FORBIDDEN")
                .message("You don't have permission to access this resource")
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "AUTHORIZATION_ERROR",
                "statusCode", 403
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Access denied", List.of(error), metadata));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(ForbiddenException ex) {
        ApiError error = ApiError.builder()
                .code("FORBIDDEN")
                .message(ex.getMessage())
                .requiredRole(ex.getRequiredRole())
                .currentRole(ex.getCurrentRole())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "AUTHORIZATION_ERROR",
                "statusCode", 403
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Access denied", List.of(error), metadata));
    }

    // ==================== NOT FOUND ERRORS (404) ====================
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEntityNotFound(EntityNotFoundException ex) {
        ApiError error = ApiError.builder()
                .code("NOT_FOUND")
                .message(ex.getMessage())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "NOT_FOUND_ERROR",
                "statusCode", 404
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Resource not found", List.of(error), metadata));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        ApiError error = ApiError.builder()
                .code("NOT_FOUND")
                .message(ex.getMessage())
                .resourceType(ex.getResourceType())
                .resourceId(ex.getResourceId())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "NOT_FOUND_ERROR",
                "statusCode", 404
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Resource not found", List.of(error), metadata));
    }

    // ==================== BUSINESS LOGIC ERRORS (409) ====================
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        ApiError error = ApiError.builder()
                .code(ex.getCode())
                .message(ex.getMessage())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "BUSINESS_LOGIC_ERROR",
                "statusCode", 409,
                "suggestion", ex.getSuggestion()
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage(), List.of(error), metadata));
    }

    /**
     * Handles email already exists exception during registration
     * Returns HTTP 409 (Conflict)
     */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex) {

        ApiError error = ApiError.builder()
                .field("email")
                .code("EMAIL_ALREADY_EXISTS")
                .message(ex.getMessage())
                .rejectedValue(ex.getEmail())
                .build();

        Map<String, Object> metadata = Map.of(
                "errorType", "DUPLICATE_ERROR",
                "statusCode", 409,
                "suggestion", "Please use a different email or try logging in"
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(
                        "Registration failed",
                        List.of(error),
                        metadata
                ));
    }

    // ==================== SERVER ERRORS (500) ====================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("Unhandled exception occurred: ", ex);

        ApiError error = ApiError.builder()
                .code("INTERNAL_SERVER_ERROR")
                .message("Unable to process request at this time")
                .build();

        String errorId = "ERR-" + System.currentTimeMillis();

        Map<String, Object> metadata = Map.of(
                "errorType", "INTERNAL_ERROR",
                "statusCode", 500,
                "errorId", errorId,
                "supportMessage", "Please contact support with error ID if problem persists"
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred", List.of(error), metadata));
    }
}
