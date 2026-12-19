-- Create a dedicated table for RLS testing

CREATE TABLE tenant_rls_test_records (
                                         id UUID PRIMARY KEY,
                                         tenant_id UUID NOT NULL,
                                         record_name VARCHAR(150) NOT NULL,
                                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Enable Row-Level Security

ALTER TABLE tenant_rls_test_records
    ENABLE ROW LEVEL SECURITY;

ALTER TABLE tenant_rls_test_records
    FORCE ROW LEVEL SECURITY;

-- Create tenant isolation policy

CREATE POLICY tenant_isolation_policy
ON tenant_rls_test_records
FOR ALL
USING (
    tenant_id =
    NULLIF(
        current_setting('app.current_tenant', true),
        ''
    )::UUID
)
WITH CHECK (
    tenant_id =
    NULLIF(
        current_setting('app.current_tenant', true),
        ''
    )::UUID
);

-- Grant application permissions

GRANT SELECT, INSERT, UPDATE, DELETE
    ON tenant_rls_test_records
    TO billnode_app;

-- Insert two test businesses

INSERT INTO tenant_rls_test_records
(id, tenant_id, record_name)
VALUES
    (
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
        '11111111-1111-1111-1111-111111111111',
        'Business A Record'
    ),
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
        '22222222-2222-2222-2222-222222222222',
        'Business B Record'
    );