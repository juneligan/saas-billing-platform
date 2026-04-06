package com.saas.billing.shared.exception;

import java.util.UUID;

public class PlanLimitExceededException extends RuntimeException {
    public PlanLimitExceededException() {
        super("Subscription not found for tenant: " );
    }
}