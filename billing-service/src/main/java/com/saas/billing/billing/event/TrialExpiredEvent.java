package com.saas.billing.billing.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrialExpiredEvent {
    private UUID    tenantId;
    private Instant expiredAt;
    private String  eventType;

    public static TrialExpiredEvent of(UUID tenantId) {
        return new TrialExpiredEvent(tenantId, Instant.now(), "TRIAL_EXPIRED");
    }
}