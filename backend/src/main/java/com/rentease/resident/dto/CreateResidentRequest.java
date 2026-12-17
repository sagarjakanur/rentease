package com.rentease.resident.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateResidentRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Size(min = 10, max = 20)
        String phone,

        @Email(message = "Please enter a valid email address")
        @Size(max = 150)
        String email,

        @Size(max = 100)
        String emergencyContact,

        @Size(max = 40)
        String idProofType,

        @Size(max = 60)
        String idProofReference,

        boolean createPortalAccount,

        @Size(min = 8, max = 72, message = "Portal password must be at least 8 characters")
        String portalPassword
) {
}
