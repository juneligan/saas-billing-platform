package com.saas.billing.shared.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class GlobalExceptionHandler {

    // ── 400 Bad Request ────────────────────────────────────────────────────────

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleMissingBody(
            HttpMessageNotReadableException ex, HttpServletRequest req) {
        log.warn("Missing request body at {}: {}", req.getRequestURI(), ex.getMessage());
        String message = (ex.getCause() != null) ? ex.getCause().getMessage() : "Request body is missing or malformed";
        return build(HttpStatus.BAD_REQUEST, message, req);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest req) {
        log.warn("Bad request at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest req) {
        log.warn("Bad request at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleMissingParam(
            MissingServletRequestParameterException ex, HttpServletRequest req) {
        String msg = "Missing required parameter: " + ex.getParameterName();
        log.warn("Missing param at {}: {}", req.getRequestURI(), msg);
        return build(HttpStatus.BAD_REQUEST, msg, req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String msg = String.format(
                "Parameter '%s' must be of type %s",
                ex.getName(),
                ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown"
        );
        log.warn("Type mismatch at {}: {}", req.getRequestURI(), msg);
        return build(HttpStatus.BAD_REQUEST, msg, req);
    }

    // ── 401 Unauthorized ───────────────────────────────────────────────────────

    @ExceptionHandler(com.saas.billing.shared.exception.InvalidCredentialsException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleInvalidCredentials(
            com.saas.billing.shared.exception.InvalidCredentialsException ex, HttpServletRequest req) {
        // Intentionally vague message — don't reveal whether email or password was wrong
        log.warn("Failed login attempt at {}", req.getRequestURI());
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), req);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleAuthentication(
            AuthenticationException ex, HttpServletRequest req) {
        log.warn("Authentication failed at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, "Authentication required", req);
    }

    @ExceptionHandler({
            com.saas.billing.shared.exception.InvalidJwtException.class,
            MalformedJwtException.class,
            UnsupportedJwtException.class,
            SignatureException.class
    })
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleInvalidJwt(
            RuntimeException ex, HttpServletRequest req) {
        log.warn("Invalid JWT at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, "Invalid or malformed JWT token", req);
    }

    @ExceptionHandler({
            com.saas.billing.shared.exception.ExpiredJwtException.class,
            ExpiredJwtException.class
    })
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleExpiredJwt(
            RuntimeException ex, HttpServletRequest req) {
        log.warn("Expired JWT at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, "JWT has expired — please log in again", req);
    }

    // ── 403 Forbidden ──────────────────────────────────────────────────────────

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest req) {
        log.warn("Access denied at {} for principal: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.FORBIDDEN, "You don't have permission to access this resource", req);
    }

    // ── 404 Not Found ──────────────────────────────────────────────────────────

    @ExceptionHandler(com.saas.billing.shared.exception.TenantNotFoundException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleTenantNotFound(
            com.saas.billing.shared.exception.TenantNotFoundException ex, HttpServletRequest req) {
        log.info("Tenant not found at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleUserNotFound(
            UserNotFoundException ex, HttpServletRequest req) {
        log.info("User not found at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleUserNotFound(
            ResourceNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    // ── 409 Conflict ───────────────────────────────────────────────────────────

    @ExceptionHandler(com.saas.billing.shared.exception.DuplicateResourceException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleDuplicate(
            com.saas.billing.shared.exception.DuplicateResourceException ex, HttpServletRequest req) {
        log.warn("Duplicate resource at {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), req);
    }

    // ── 422 Unprocessable — validation failures ────────────────────────────────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<com.saas.billing.shared.exception.ErrorResponse.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> new com.saas.billing.shared.exception.ErrorResponse.FieldError(e.getField(), e.getDefaultMessage()))
                .toList();

        log.warn("Validation failed at {}: {}", req.getRequestURI(), fieldErrors);

        com.saas.billing.shared.exception.ErrorResponse body = com.saas.billing.shared.exception.ErrorResponse.ofFields(
                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                "Validation failed",
                "One or more fields are invalid",
                req.getRequestURI(),
                fieldErrors
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(body);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleValidation(
            IllegalStateException ex, HttpServletRequest req) {

        com.saas.billing.shared.exception.ErrorResponse body = com.saas.billing.shared.exception.ErrorResponse.ofFields(
                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                ex.getMessage(),
                ex.getMessage(),
                req.getRequestURI(),
                null
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(body);
    }

    // 429 TOO MANY REQUEST
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(
            ResponseStatusException ex, HttpServletRequest request) {
        int status = ex.getStatusCode().value();
        String error = ex.getStatusCode() instanceof HttpStatus hs
                ? hs.getReasonPhrase()
                : "Error";
        return ResponseEntity
                .status(status)
                .body(ErrorResponse.of(status, error, ex.getReason(), request.getRequestURI()));
    }

    // ── 500 Internal Server Error ──────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> handleGeneric(
            Exception ex, HttpServletRequest req) {
        // Log full stack trace for unexpected errors
        log.error("Unexpected error at {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred — please try again later", req);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private ResponseEntity<com.saas.billing.shared.exception.ErrorResponse> build(
            HttpStatus status, String message, HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(com.saas.billing.shared.exception.ErrorResponse.of(
                        status.value(),
                        status.getReasonPhrase(),
                        message,
                        req.getRequestURI()
                ));
    }
}