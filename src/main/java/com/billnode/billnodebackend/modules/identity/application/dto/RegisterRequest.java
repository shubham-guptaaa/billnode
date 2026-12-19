package com.billnode.billnodebackend.modules.identity.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank
        @Size(max = 150)
        String fullName,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotBlank
        @Size(max = 200)
        String businessName,

        @Email
        @Size(max = 255)
        String businessEmail,

        @Size(max = 20)
        String businessPhone,

        @Size(max = 15)
        String gstin,

        @Size(max = 50)
        String businessType
) {
}