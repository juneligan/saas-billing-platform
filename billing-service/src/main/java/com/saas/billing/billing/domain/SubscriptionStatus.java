package com.saas.billing.billing.domain;

public enum SubscriptionStatus {
    TRIALING,   // within free trial window
    ACTIVE,     // paid and active
    PAST_DUE,   // payment failed
    CANCELLED,  // explicitly cancelled
    EXPIRED     // trial ended, no plan chosen
}