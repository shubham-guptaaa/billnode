-- ==========================================
-- V1: Identity and Multi-Tenant Foundation
-- ==========================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. Users
CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       full_name VARCHAR(150) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       phone VARCHAR(20),
                       is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                       status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT uq_users_email UNIQUE (email),
                       CONSTRAINT chk_users_status
                           CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED'))
);

-- 2. Tenants (Businesses)
CREATE TABLE tenants (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         business_name VARCHAR(200) NOT NULL,
                         business_email VARCHAR(255),
                         business_phone VARCHAR(20),
                         gstin VARCHAR(15),
                         business_type VARCHAR(50),
                         status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT uq_tenants_gstin UNIQUE (gstin),
                         CONSTRAINT chk_tenants_status
                             CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);

-- 3. User-Business Memberships
CREATE TABLE tenant_memberships (
                                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                    tenant_id UUID NOT NULL,
                                    user_id UUID NOT NULL,
                                    role VARCHAR(30) NOT NULL DEFAULT 'STAFF',
                                    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                                    joined_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                    CONSTRAINT fk_membership_tenant
                                        FOREIGN KEY (tenant_id) REFERENCES tenants(id),
                                    CONSTRAINT fk_membership_user
                                        FOREIGN KEY (user_id) REFERENCES users(id),
                                    CONSTRAINT uq_tenant_user UNIQUE (tenant_id, user_id),
                                    CONSTRAINT chk_membership_role
                                        CHECK (role IN ('OWNER', 'ADMIN', 'MANAGER', 'STAFF')),
                                    CONSTRAINT chk_membership_status
                                        CHECK (status IN ('ACTIVE', 'INACTIVE', 'INVITED'))
);

-- Indexes
CREATE INDEX idx_memberships_user_id
    ON tenant_memberships(user_id);

CREATE INDEX idx_memberships_tenant_id
    ON tenant_memberships(tenant_id);

CREATE INDEX idx_tenants_status
    ON tenants(status);