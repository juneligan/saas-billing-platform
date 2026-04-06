package com.saas.billing.billing.dto;

import com.saas.billing.billing.domain.SubscriptionStatus;

import java.time.Instant;
import java.util.UUID;

public record SubscriptionResponse(
    UUID               id,
    UUID               tenantId,
    PlanResponse       plan,
    PlanResponse       previousPlan,
    SubscriptionStatus status,
    Instant            currentPeriodStart,
    Instant            currentPeriodEnd,
    boolean            trialing
) {}