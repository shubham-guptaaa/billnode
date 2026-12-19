package com.billnode.billnodebackend.common.tenant;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TenantTransactionService {

    private final JdbcTemplate jdbcTemplate;
    private final TenantDatabaseContext tenantDatabaseContext;

    public TenantTransactionService(
            JdbcTemplate jdbcTemplate,
            TenantDatabaseContext tenantDatabaseContext) {

        this.jdbcTemplate = jdbcTemplate;
        this.tenantDatabaseContext = tenantDatabaseContext;
    }

    @Transactional
    public UUID verifyTenantContext() {

        UUID tenantId = TenantContext.getTenantId();

        if (tenantId == null) {
            throw new IllegalStateException(
                    "Tenant context is not available"
            );
        }

        // Set tenant ID inside the current database transaction
        tenantDatabaseContext.setTenantId(tenantId);

        // Read the tenant ID back from PostgreSQL
        String databaseTenantId = jdbcTemplate.queryForObject(
                "SELECT current_setting('app.current_tenant', true)",
                String.class
        );

        if (!tenantId.toString().equals(databaseTenantId)) {
            throw new IllegalStateException(
                    "Database tenant context verification failed"
            );
        }

        return UUID.fromString(databaseTenantId);
    }
}