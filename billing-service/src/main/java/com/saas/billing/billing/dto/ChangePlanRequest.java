package com.saas.billing.billing.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePlanRequest(
    @NotBlank String planName   // FREE, PRO, ENTERPRISE
) {}