package com.billnode.billnodebackend.modules.tenant.presentation.rest.controller;

import com.billnode.billnodebackend.modules.tenant.application.dto.MyBusinessResponse;
import com.billnode.billnodebackend.modules.tenant.application.service.TenantService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping("/my-businesses")
    public ResponseEntity<List<MyBusinessResponse>> getMyBusinesses(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                tenantService.getMyBusinesses(userId)
        );
    }
}