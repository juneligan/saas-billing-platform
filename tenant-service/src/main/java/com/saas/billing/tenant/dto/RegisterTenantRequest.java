package com.saas.billing.tenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterTenantRequest(

    @NotBlank @Size(min = 2, max = 100)
    String name,

    // slug: lowercase letters, numbers, hyphens only
    @NotBlank @Size(min = 2, max = 50)
    @Pattern(regexp = "^[a-z0-9-]+$", message = "Slug must be lowercase letters, numbers, or hyphens")
    String slug,

    @NotBlank @Email
    String email,

    @NotBlank @Size(min = 8)
    String password,

    String fullName
) {}