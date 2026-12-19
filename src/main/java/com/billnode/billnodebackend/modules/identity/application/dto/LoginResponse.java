package com.billnode.billnodebackend.modules.identity.application.dto;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        String fullName,
        String email
) {
}