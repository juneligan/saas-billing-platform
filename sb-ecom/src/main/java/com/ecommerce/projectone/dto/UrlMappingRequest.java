package com.ecommerce.projectone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UrlMappingRequest(
        @NotBlank String originalUrl,
        @NotBlank String shortUrl,
        @NotNull Integer clickCount,
        @NotNull LocalDateTime createdAt,
        @NotNull LocalDateTime updatedAt,
        @NotNull UUID userId
) {}
