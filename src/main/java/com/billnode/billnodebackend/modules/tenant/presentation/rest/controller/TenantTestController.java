package com.billnode.billnodebackend.modules.tenant.presentation.rest.controller;

import com.billnode.billnodebackend.common.tenant.TenantContext;
import com.billnode.billnodebackend.common.tenant.TenantTransactionService;
import com.billnode.billnodebackend.modules.tenant.application.service.TenantRlsTestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant-test")
public class TenantTestController {

    private final TenantTransactionService tenantTransactionService;
    private final TenantRlsTestService tenantRlsTestService;

    public TenantTestController(
            TenantTransactionService tenantTransactionService,
            TenantRlsTestService tenantRlsTestService) {

        this.tenantTransactionService = tenantTransactionService;
        this.tenantRlsTestService = tenantRlsTestService;
    }

    @GetMapping("/context")
    public ResponseEntity<Map<String, Object>> getTenantContext() {

        UUID tenantId = TenantContext.getTenantId();

        if (tenantId == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Tenant context not available")
            );
        }

        return ResponseEntity.ok(Map.of(
                "message", "Java tenant context established",
                "tenantId", tenantId
        ));
    }

    @GetMapping("/database-context")
    public ResponseEntity<Map<String, Object>> getDatabaseTenantContext() {

        UUID databaseTenantId =
                tenantTransactionService.verifyTenantContext();

        return ResponseEntity.ok(Map.of(
                "message", "Database tenant context verified",
                "databaseTenantId", databaseTenantId
        ));
    }

    @GetMapping("/rls-records")
    public ResponseEntity<Map<String, Object>> getRlsRecords() {

        List<String> records = tenantRlsTestService.getVisibleRecords();

        return ResponseEntity.ok(Map.of(
                "message", "Tenant RLS applied successfully",
                "tenantId", TenantContext.getTenantId(),
                "visibleRecords", records,
                "count", records.size()
        ));
    }
}