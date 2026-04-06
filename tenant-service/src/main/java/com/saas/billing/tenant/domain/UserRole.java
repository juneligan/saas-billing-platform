package com.saas.billing.tenant.domain;

public enum UserRole {
    OWNER,    // Can manage billing, users, settings
    ADMIN,    // Can manage users
    MEMBER    // Read-only access
}