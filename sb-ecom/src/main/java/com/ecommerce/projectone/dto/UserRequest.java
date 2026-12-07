package com.ecommerce.projectone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserRequest(
        @NotBlank String username,
        @NotBlank String email,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String password,
        @NotBlank String role,
        @NotBlank String phoneNumber,
        @NotBlank String profileImageUrl,
        @NotNull Boolean enabled,
        @NotNull Boolean accountNonExpired,
        @NotNull Boolean accountNonLocked,
        @NotNull Boolean credentialsNonExpired
) {}
