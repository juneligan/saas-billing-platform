package com.saas.billing.tenant.dto;

import com.saas.billing.tenant.domain.TenantStatus;
import java.time.Instant;
import java.util.UUID;

public record TenantResponse(
    UUID id,
    String name,
    String slug,
    String email,
    TenantStatus status,
    Instant createdAt
) {}