package com.ecommerce.projectone.controller;

import com.ecommerce.projectone.dto.ClickEventRequest;
import com.ecommerce.projectone.dto.ClickEventResponse;
import com.ecommerce.projectone.response.ApiResponse;
import com.ecommerce.projectone.response.Meta;
import com.ecommerce.projectone.service.ClickEventService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.slf4j.MDC;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/click-events")
public class ClickEventController {

    private final ClickEventService service;


    public ClickEventController(ClickEventService service) {
        this.service = service;

    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ClickEventResponse>>> findAll(
            HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.findAll(), buildMeta(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClickEventResponse>> findById(
            @PathVariable Integer id, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(id), buildMeta(request)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ClickEventResponse>> create(
            @Valid @RequestBody ClickEventRequest body, HttpServletRequest request) {
        ClickEventResponse created = service.create(body);
        return ResponseEntity.created(URI.create("/api/v1/click-events/" + created.id()))
                .body(ApiResponse.success(created, buildMeta(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClickEventResponse>> update(
            @PathVariable Integer id, @Valid @RequestBody ClickEventRequest body,
            HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(id, body), buildMeta(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Integer id, HttpServletRequest request) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, buildMeta(request)));
    }

    private Meta buildMeta(HttpServletRequest request) {
        String requestId = Optional.ofNullable(request.getHeader("X-Request-Id"))
                .orElse(UUID.randomUUID().toString());
        return new Meta(requestId, MDC.get("traceId"), Instant.now());
    }
}
