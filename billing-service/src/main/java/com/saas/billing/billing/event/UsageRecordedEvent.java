package com.saas.billing.billing.event;

import com.saas.billing.billing.domain.FeatureType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsageRecordedEvent {
    private UUID tenantId;
    private FeatureType feature;
    private int quantity;
    private long newTotal;
    private String period;
    private Instant recordedAt;
}