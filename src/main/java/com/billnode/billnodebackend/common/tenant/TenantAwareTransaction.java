package com.billnode.billnodebackend.common.tenant;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;
import java.util.function.Supplier;

@Component
public class TenantAwareTransaction {

    private final TransactionTemplate transactionTemplate;
    private final TenantDatabaseContext tenantDatabaseContext;

    public TenantAwareTransaction(
            PlatformTransactionManager transactionManager,
            TenantDatabaseContext tenantDatabaseContext) {

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);

        this.tenantDatabaseContext = tenantDatabaseContext;
    }

    public <T> T execute(Supplier<T> operation) {

        return transactionTemplate.execute(status -> {

            UUID tenantId = TenantContext.getTenantId();

            if (tenantId == null) {
                throw new IllegalStateException(
                        "Tenant context is not available"
                );
            }

            tenantDatabaseContext.setTenantId(tenantId);

            return operation.get();
        });
    }
}