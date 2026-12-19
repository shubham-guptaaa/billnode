CREATE TABLE business_profiles (
                                   id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                   tenant_id UUID NOT NULL UNIQUE
                                       REFERENCES tenants(id) ON DELETE CASCADE,

                                   legal_business_name VARCHAR(200) NOT NULL,
                                   trade_name VARCHAR(200),

                                   gstin VARCHAR(15),
                                   pan VARCHAR(10),

                                   email VARCHAR(255),
                                   phone VARCHAR(20),

                                   address_line1 VARCHAR(255),
                                   address_line2 VARCHAR(255),

                                   city VARCHAR(100),
                                   state VARCHAR(100),
                                   state_code VARCHAR(2),
                                   postal_code VARCHAR(20),

                                   country VARCHAR(100) NOT NULL DEFAULT 'India',

                                   created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE business_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE business_profiles FORCE ROW LEVEL SECURITY;

CREATE POLICY business_profiles_tenant_policy
ON business_profiles
FOR ALL
USING (
    tenant_id = app.current_tenant_id()
)
WITH CHECK (
    tenant_id = app.current_tenant_id()
);

GRANT SELECT, INSERT, UPDATE, DELETE
    ON business_profiles TO billnode_app;