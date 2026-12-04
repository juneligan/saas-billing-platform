package com.ecommerce.projectone.response;

import java.time.Instant;

public record Meta(String requestId, String traceId, Instant timestamp) {
}
