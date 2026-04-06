-- Tenants table (lives in the public schema — shared across all tenants)
CREATE TABLE IF NOT EXISTS tenants (
                                       id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100)  NOT NULL UNIQUE,
    slug        VARCHAR(50)   NOT NULL UNIQUE,
    email       VARCHAR(255)  NOT NULL UNIQUE,
    schema_name VARCHAR(63)   NOT NULL UNIQUE,
    status      VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ   NOT NULL DEFAULT now()
    );

-- Users table (also in public schema — tenant_id links them)
CREATE TABLE IF NOT EXISTS users (
                                     id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id     UUID          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    email         VARCHAR(255)  NOT NULL,
    password_hash VARCHAR(255)  NOT NULL,
    full_name     VARCHAR(100),
    role          VARCHAR(20)   NOT NULL DEFAULT 'MEMBER',
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    UNIQUE (email, tenant_id)
    );

-- Index for fast JWT validation lookups
CREATE INDEX idx_users_email_tenant ON users(email, tenant_id);
CREATE INDEX idx_tenants_slug ON tenants(slug);