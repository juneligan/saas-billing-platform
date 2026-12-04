package com.ecommerce.projectone.exception;

import com.ecommerce.projectone.response.ApiError;
import com.ecommerce.projectone.response.ApiResponse;
import com.ecommerce.projectone.response.FieldErrorDetail;
import com.ecommerce.projectone.response.Meta;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(
            HttpServletRequest request, BusinessException exception) {
        ApiError error = new ApiError(exception.getCode(), exception.getMessage(), null);
        return ResponseEntity.status(exception.getHttpStatus())
                .body(ApiResponse.error(error, buildMeta(request)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationError(
            HttpServletRequest request, MethodArgumentNotValidException exception) {
        List<FieldErrorDetail> details = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> new FieldErrorDetail(
                        fieldError.getField(), fieldError.getDefaultMessage()))
                .toList();
        ApiError error = new ApiError(
                "VALIDATION_ERROR", "Validation failed for one or more fields.", details);
        return ResponseEntity.badRequest().body(ApiResponse.error(error, buildMeta(request)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedError(
            HttpServletRequest request, Exception exception) {
        log.error("Unhandled exception occurred", exception);
        ApiError error = new ApiError(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred. Please try again later.",
                null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(error, buildMeta(request)));
    }

    private Meta buildMeta(HttpServletRequest request) {
        String requestId = Optional.ofNullable(request.getHeader("X-Request-Id"))
                .orElse(UUID.randomUUID().toString());
        return new Meta(requestId, MDC.get("traceId"), Instant.now());
    }
}
