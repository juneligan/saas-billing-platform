package com.ecommerce.projectone.dto;

import java.time.LocalDateTime;

public record ClickEventResponse(
        Integer id,
        LocalDateTime clickTimestamp,
        Integer urlMappingId
) {}
