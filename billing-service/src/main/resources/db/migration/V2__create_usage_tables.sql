CREATE TABLE usage_events (
                              id                BIGSERIAL PRIMARY KEY,
                              tenant_id         UUID NOT NULL,
                              feature           VARCHAR(50) NOT NULL,
                              quantity          INTEGER NOT NULL DEFAULT 1,
                              recorded_at       TIMESTAMP NOT NULL DEFAULT NOW(),
                              metadata          JSONB
);

CREATE INDEX idx_usage_events_tenant_id     ON usage_events(tenant_id);
CREATE INDEX idx_usage_events_recorded_at   ON usage_events(recorded_at);
CREATE INDEX idx_usage_events_tenant_feature ON usage_events(tenant_id, feature);

CREATE TABLE usage_records (
                               id            BIGSERIAL PRIMARY KEY,
                               tenant_id     UUID NOT NULL,
                               feature       VARCHAR(50) NOT NULL,
                               period        VARCHAR(7) NOT NULL,   -- format: yyyy-MM
                               total_usage   BIGINT NOT NULL DEFAULT 0,
                               last_synced   TIMESTAMP NOT NULL DEFAULT NOW(),
                               CONSTRAINT uq_usage_records_tenant_feature_period UNIQUE (tenant_id, feature, period)
);

CREATE INDEX idx_usage_records_tenant_id ON usage_records(tenant_id);
CREATE INDEX idx_usage_records_period    ON usage_records(period);