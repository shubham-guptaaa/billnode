package com.billnode.billnodebackend.modules.identity.application.dto;

import java.util.UUID;

public record RegisterResponse(
        UUID userId,
        UUID tenantId,
        String fullName,
        String email,
        String businessName,
        String role,
        String message
) {
}