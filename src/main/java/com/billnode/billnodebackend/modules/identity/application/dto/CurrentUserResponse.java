package com.billnode.billnodebackend.modules.identity.application.dto;

import java.util.UUID;

public record CurrentUserResponse(
        UUID userId,
        String fullName,
        String email
) {}