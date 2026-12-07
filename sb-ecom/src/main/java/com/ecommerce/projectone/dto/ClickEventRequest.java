package com.ecommerce.projectone.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ClickEventRequest(
        @NotNull LocalDateTime clickTimestamp,
        @NotNull Integer urlMappingId
) {}
