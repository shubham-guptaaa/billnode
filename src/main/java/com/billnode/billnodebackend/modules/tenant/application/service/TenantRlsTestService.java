package com.billnode.billnodebackend.modules.tenant.application.service;

import com.billnode.billnodebackend.common.tenant.TenantAwareTransaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TenantRlsTestService {

    private final TenantAwareTransaction tenantAwareTransaction;
    private final JdbcTemplate jdbcTemplate;

    public TenantRlsTestService(
            TenantAwareTransaction tenantAwareTransaction,
            JdbcTemplate jdbcTemplate) {

        this.tenantAwareTransaction = tenantAwareTransaction;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> getVisibleRecords() {

        return tenantAwareTransaction.execute(() ->
                jdbcTemplate.queryForList(
                        """
                        SELECT record_name
                        FROM tenant_rls_test_records
                        ORDER BY record_name
                        """,
                        String.class
                )
        );
    }
}