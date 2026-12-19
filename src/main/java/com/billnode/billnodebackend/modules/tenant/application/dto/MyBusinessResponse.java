package com.billnode.billnodebackend.modules.tenant.application.dto;

import java.util.UUID;

public record MyBusinessResponse(
        UUID tenantId,
        String businessName,
        String gstin,
        String role
) {}