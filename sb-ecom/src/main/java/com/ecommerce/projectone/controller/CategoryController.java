package com.ecommerce.projectone.controller;

import com.ecommerce.projectone.dto.CategoryRequest;
import com.ecommerce.projectone.dto.CategoryResponse;
import com.ecommerce.projectone.response.ApiResponse;
import com.ecommerce.projectone.response.Meta;
import com.ecommerce.projectone.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.slf4j.MDC;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> findAll(
            HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.findAll(), buildMeta(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> findById(
            @PathVariable Long id, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(id), buildMeta(request)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CategoryRequest body, HttpServletRequest request) {
        CategoryResponse created = service.create(body);
        return ResponseEntity.created(URI.create("/api/v1/categories/" + created.id()))
                .body(ApiResponse.success(created, buildMeta(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id, @Valid @RequestBody CategoryRequest body,
            HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(id, body), buildMeta(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id, HttpServletRequest request) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, buildMeta(request)));
    }

    private Meta buildMeta(HttpServletRequest request) {
        String requestId = Optional.ofNullable(request.getHeader("X-Request-Id"))
                .orElse(UUID.randomUUID().toString());
        return new Meta(requestId, MDC.get("traceId"), Instant.now());
    }
}
