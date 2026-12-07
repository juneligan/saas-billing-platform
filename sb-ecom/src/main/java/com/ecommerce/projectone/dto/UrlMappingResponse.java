package com.ecommerce.projectone.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UrlMappingResponse(
        Integer id,
        String originalUrl,
        String shortUrl,
        Integer clickCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        UUID userId,
        List<Integer> clickEvents
) {}
