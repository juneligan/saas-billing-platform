CREATE TABLE payment_methods (
                                 id              BIGSERIAL PRIMARY KEY,
                                 tenant_id       UUID NOT NULL,
                                 card_last_four  VARCHAR(4) NOT NULL,
                                 card_brand      VARCHAR(20) NOT NULL,
                                 expiry_month    INTEGER NOT NULL,
                                 expiry_year     INTEGER NOT NULL,
                                 is_default      BOOLEAN NOT NULL DEFAULT true,
                                 flagged         BOOLEAN NOT NULL DEFAULT false,
                                 created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payment_methods_tenant_id ON payment_methods(tenant_id);

CREATE TABLE invoices (
                          id              BIGSERIAL PRIMARY KEY,
                          tenant_id       UUID NOT NULL,
                          plan_name       VARCHAR(50) NOT NULL,
                          period          VARCHAR(7) NOT NULL,         -- yyyy-MM
                          base_amount     NUMERIC(10,2) NOT NULL,
                          overage_amount  NUMERIC(10,2) NOT NULL DEFAULT 0.00,
                          total_amount    NUMERIC(10,2) NOT NULL,
                          status          VARCHAR(20) NOT NULL,        -- PENDING, PAID, FAILED, REFUNDED
                          trigger_type    VARCHAR(30) NOT NULL,        -- SUBSCRIPTION_UPGRADE, TRIAL_EXPIRY, MANUAL, RECURRING
                          created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
                          paid_at         TIMESTAMP
);

CREATE INDEX idx_invoices_tenant_id ON invoices(tenant_id);
CREATE INDEX idx_invoices_status    ON invoices(status);
CREATE INDEX idx_invoices_period    ON invoices(period);

CREATE TABLE payment_transactions (
                                      id                  BIGSERIAL PRIMARY KEY,
                                      invoice_id          BIGINT NOT NULL REFERENCES invoices(id),
                                      tenant_id           UUID NOT NULL,
                                      amount              NUMERIC(10,2) NOT NULL,
                                      status              VARCHAR(20) NOT NULL,    -- SUCCESS, FAILED, REFUNDED
                                      failure_reason      VARCHAR(255),
                                      processor_ref       VARCHAR(100),            -- mock reference ID
                                      attempt_number      INTEGER NOT NULL DEFAULT 1,
                                      created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payment_transactions_invoice_id ON payment_transactions(invoice_id);
CREATE INDEX idx_payment_transactions_tenant_id  ON payment_transactions(tenant_id);