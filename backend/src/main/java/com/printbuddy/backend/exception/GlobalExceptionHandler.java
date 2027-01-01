package com.printbuddy.backend.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts expected exceptions into consistent JSON error responses.
 * Never expose raw SQL errors, stack traces or rejected password values.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // A user attempted to register an email already known to the application.
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateEmail(
            DuplicateEmailException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(InvalidRegistrationException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidRegistration(
            InvalidRegistrationException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    // @Valid failed. Return field names and safe validation messages only.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                fieldErrors.putIfAbsent(
                        fieldError.getField(),
                        fieldError.getDefaultMessage() == null
                                ? "Invalid value" : fieldError.getDefaultMessage()
                )
        );

        return error(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
    }

    // Malformed JSON or invalid request body types.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleMalformedJson(
            HttpMessageNotReadableException ex) {
        return error(HttpStatus.BAD_REQUEST, "Invalid JSON request body", Map.of());
    }

    // Protect against concurrent duplicate inserts and other database constraints.
    // Use a generic message here because not every constraint violation is an email conflict.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataConflict(
            DataIntegrityViolationException ex) {
        return error(HttpStatus.CONFLICT,
                "Request conflicts with a database constraint", Map.of());
    }

    // Reuse the same error structure for every handled exception.
    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status, String message, Map<String, String> errors) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("message", message);
        body.put("errors", errors);

        return ResponseEntity.status(status).body(body);
    }
}