package com.rentease.organization;

import com.rentease.common.api.ApiResponse;
import com.rentease.organization.dto.AuditLogResponse;
import com.rentease.organization.dto.CreateStaffRequest;
import com.rentease.organization.dto.OrganizationSettingsResponse;
import com.rentease.organization.dto.StaffMemberResponse;
import com.rentease.organization.dto.UpdateOrganizationSettingsRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Organization settings, UPI payment details, and staff management endpoints.
 */
@RestController
@RequestMapping("/api/organization")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping("/settings")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<OrganizationSettingsResponse> getSettings() {
        return ApiResponse.ok(organizationService.getCurrentSettings());
    }

    @PutMapping("/settings")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<OrganizationSettingsResponse> updateSettings(
            @Valid @RequestBody UpdateOrganizationSettingsRequest request
    ) {
        return ApiResponse.ok("Settings updated successfully", organizationService.updateCurrentSettings(request));
    }

    @GetMapping("/staff")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<List<StaffMemberResponse>> listStaff() {
        return ApiResponse.ok(organizationService.listStaff());
    }

    @PostMapping("/staff")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<StaffMemberResponse>> createManager(
            @Valid @RequestBody CreateStaffRequest request
    ) {
        StaffMemberResponse created = organizationService.createManager(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Manager account created", created));
    }

    @PatchMapping("/staff/{memberId}/toggle-active")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<StaffMemberResponse> toggleStaffActive(@PathVariable UUID memberId) {
        return ApiResponse.ok("Staff status updated", organizationService.toggleStaffActive(memberId));
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<List<AuditLogResponse>> listAuditLogs() {
        return ApiResponse.ok(organizationService.listAuditLogs());
    }
}
