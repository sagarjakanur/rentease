package com.rentease.organization;

import com.rentease.common.api.ApiResponse;
import com.rentease.organization.dto.AdminOrganizationResponse;
import com.rentease.organization.dto.UpdateOrganizationStatusRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Platform administration endpoints restricted to SUPER_ADMIN.
 */
@RestController
@RequestMapping("/api/admin/organizations")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {

    private final OrganizationService organizationService;

    public AdminController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping
    public ApiResponse<List<AdminOrganizationResponse>> listOrganizations() {
        return ApiResponse.ok(organizationService.listAllOrganizationsForAdmin());
    }

    @PatchMapping("/{organizationId}/status")
    public ApiResponse<AdminOrganizationResponse> updateStatus(
            @PathVariable UUID organizationId,
            @Valid @RequestBody UpdateOrganizationStatusRequest request
    ) {
        return ApiResponse.ok(
                "Organization status updated",
                organizationService.updateOrganizationStatus(organizationId, request.status())
        );
    }
}
