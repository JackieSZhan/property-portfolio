package com.jackie.propertyportfolio.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Returns 404 when a requested resource cannot be found.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            ResourceNotFoundException exception, HttpServletRequest request) {

        ErrorResponse error = buildHelper(HttpStatus.NOT_FOUND, exception.getMessage(), request, null);
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    // Returns 409 when a resource already exists according to business rules.
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResourceException(
            DuplicateResourceException exception, HttpServletRequest request) {

        ErrorResponse error = buildHelper(HttpStatus.CONFLICT, exception.getMessage(), request, null);
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    // Returns 400 with field-specific messages when an @Valid request fails validation.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception, HttpServletRequest request) {

        List<String> validationErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .toList();

        ErrorResponse error = buildHelper(
                HttpStatus.BAD_REQUEST,
                "Validation failed for one or more fields",
                request,
                validationErrors
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // Returns 400 when application code rejects an invalid argument.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException exception, HttpServletRequest request) {

        ErrorResponse error = buildHelper(HttpStatus.BAD_REQUEST, exception.getMessage(), request, null);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // Returns 409 when an operation violates a database constraint.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException exception, HttpServletRequest request) {

        ErrorResponse error = buildHelper(
                HttpStatus.CONFLICT,
                "The operation conflicts with an existing database record",
                request,
                null
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    // Final fallback for unexpected errors. Internal exception details are not exposed.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception exception, HttpServletRequest request) {

        ErrorResponse error = buildHelper(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.",
                request,
                null
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ErrorResponse buildHelper(HttpStatus status, String message,
                                      HttpServletRequest request, List<String> validationErrors) {

        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .message(message)
                .path(request.getRequestURI())
                .validationErrors(validationErrors)
                .build();
    }

}
