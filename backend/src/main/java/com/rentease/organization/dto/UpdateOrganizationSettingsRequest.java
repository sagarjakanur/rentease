package com.rentease.organization.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateOrganizationSettingsRequest(
        @NotBlank(message = "Business name is required")
        @Size(max = 150)
        String name,

        @Size(max = 20)
        String phone,

        @Email(message = "Please enter a valid email address")
        @Size(max = 150)
        String email,

        @Size(max = 100)
        String upiId,

        @Size(max = 150)
        String upiPayeeName
) {
}
