package com.ecommerce.projectone.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
        @NotBlank String categoryName,
        @NotBlank String categoryDescription
) {}
