package com.clubmanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global Exception Handler — catches all exceptions thrown by controllers
 * and returns consistent, structured JSON error responses.
 *
 * Demonstrates:
 * - Exception Handling (centralized via @RestControllerAdvice)
 * - Stream API and Lambda Expressions (in validation error mapping)
 * - Collection Framework (Map for error response)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ─── Custom Business Exceptions ────────────────────────────

    @ExceptionHandler(VenueConflictException.class)
    public ResponseEntity<Map<String, Object>> handleVenueConflict(VenueConflictException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, "VENUE_CONFLICT", ex.getMessage());
    }

    @ExceptionHandler(VenueNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleVenueNotFound(VenueNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "VENUE_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(BudgetExceededException.class)
    public ResponseEntity<Map<String, Object>> handleBudgetExceeded(BudgetExceededException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "BUDGET_EXCEEDED", ex.getMessage());
    }

    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleEventNotFound(EventNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "EVENT_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedActionException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(UnauthorizedActionException ex) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "UNAUTHORIZED_ACTION", ex.getMessage());
    }

    @ExceptionHandler(ClubNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleClubNotFound(ClubNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "CLUB_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", ex.getMessage());
    }

    // ─── Validation Exceptions ─────────────────────────────────

    /**
     * Handles Jakarta Validation errors (@Valid failures).
     * Uses Stream API and Lambda to extract field-level error messages.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        // Lambda + Stream API: map field errors to field→message pairs
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null
                                ? fieldError.getDefaultMessage()
                                : "Invalid value",
                        (existing, replacement) -> existing // handle duplicate keys
                ));

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "VALIDATION_FAILED");
        response.put("fieldErrors", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // ─── Catch-All ─────────────────────────────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "BAD_REQUEST", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR", "An unexpected error occurred: " + ex.getMessage());
    }

    // ─── Helper ────────────────────────────────────────────────

    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            HttpStatus status, String errorCode, String message) {

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("status", status.value());
        response.put("error", errorCode);
        response.put("message", message);

        return ResponseEntity.status(status).body(response);
    }
}
