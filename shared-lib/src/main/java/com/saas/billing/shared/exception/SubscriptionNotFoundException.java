package com.saas.billing.shared.exception;

import java.util.UUID;

public class SubscriptionNotFoundException extends ResourceNotFoundException {
    public SubscriptionNotFoundException(UUID tenantId) {
        super("Subscription not found for tenant: " + tenantId);
    }
}