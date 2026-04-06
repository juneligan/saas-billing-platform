CREATE TABLE IF NOT EXISTS plans (
    id                      UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    name                    VARCHAR(50)   NOT NULL UNIQUE,
    monthly_price           NUMERIC(10,2) NOT NULL,
    max_users               INTEGER       NOT NULL,
    max_api_calls_per_month INTEGER       NOT NULL,
    active                  BOOLEAN       NOT NULL DEFAULT TRUE,
    description             VARCHAR(500),
    created_at              TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ   NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS subscriptions (
    id                   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id            UUID        NOT NULL UNIQUE,
    plan_id              UUID        NOT NULL REFERENCES plans(id),
    previous_plan_id     UUID        REFERENCES plans(id),
    status               VARCHAR(20) NOT NULL DEFAULT 'TRIALING',
    current_period_start TIMESTAMPTZ NOT NULL,
    current_period_end   TIMESTAMPTZ NOT NULL,
    cancelled_at         TIMESTAMPTZ,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS trials (
    id               UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id        UUID        NOT NULL UNIQUE,
    starts_at        TIMESTAMPTZ NOT NULL,
    ends_at          TIMESTAMPTZ NOT NULL,
    expired_notified BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE INDEX idx_subscriptions_tenant  ON subscriptions(tenant_id);
CREATE INDEX idx_subscriptions_status  ON subscriptions(status);
CREATE INDEX idx_trials_tenant         ON trials(tenant_id);
CREATE INDEX idx_trials_ends_at        ON trials(ends_at);

-- Seed the 3 base plans on first migration
INSERT INTO plans (name, monthly_price, max_users, max_api_calls_per_month, description)
VALUES
    ('FREE',       0.00,   3,    1000,   'For individuals and small experiments'),
    ('PRO',       29.00,  10,   50000,   'For growing teams'),
    ('ENTERPRISE',99.00,  -1,      -1,   'Unlimited users and API calls');