package com.billnode.billnodebackend.common.tenant;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Component
public class TenantDatabaseContext {

    private final JdbcTemplate jdbcTemplate;

    public TenantDatabaseContext(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void setTenantId(UUID tenantId) {

        if (!TransactionSynchronizationManager
                .isActualTransactionActive()) {
            throw new IllegalStateException(
                    "Tenant database context requires an active transaction"
            );
        }

        if (tenantId == null) {
            throw new IllegalArgumentException(
                    "Tenant ID cannot be null"
            );
        }

        jdbcTemplate.queryForObject(
                "SELECT set_config('app.current_tenant', ?, true)",
                String.class,
                tenantId.toString()
        );
    }
}