package com.saas.billing.tenant.controller;

import com.saas.billing.tenant.dto.AuthResponse;
import com.saas.billing.tenant.dto.LoginRequest;
import com.saas.billing.tenant.dto.RegisterTenantRequest;
import com.saas.billing.tenant.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController {

    private final TenantService tenantService;

    // POST /api/v1/tenants/register  — creates tenant + owner user
    @PostMapping("/tenants/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterTenantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tenantService.register(request));
    }

    // POST /api/v1/auth/login?tenantId=<uuid>
    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            @RequestParam UUID tenantId) {
        return ResponseEntity.ok(tenantService.login(request, tenantId));
    }
}