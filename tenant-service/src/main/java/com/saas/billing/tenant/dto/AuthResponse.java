package com.saas.billing.tenant.dto;

import java.util.UUID;

public record AuthResponse(
    String token,
    String email,
    UUID tenantId,
    String tenantName,
    String role
) {}