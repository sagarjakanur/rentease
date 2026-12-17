package com.rentease.maintenance;

import com.rentease.common.api.ApiResponse;
import com.rentease.maintenance.dto.CreateMaintenanceRequest;
import com.rentease.maintenance.dto.MaintenanceResponse;
import com.rentease.maintenance.dto.UpdateMaintenanceStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Maintenance complaint endpoints for owners, managers, and residents.
 */
@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<List<MaintenanceResponse>> listAll() {
        return ApiResponse.ok(maintenanceService.listAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceResponse>> createForStaff(
            @Valid @RequestBody CreateMaintenanceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Complaint recorded", maintenanceService.createForStaff(request)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('RESIDENT')")
    public ApiResponse<List<MaintenanceResponse>> listMine() {
        return ApiResponse.ok(maintenanceService.listMine());
    }

    @PostMapping("/my")
    @PreAuthorize("hasRole('RESIDENT')")
    public ResponseEntity<ApiResponse<MaintenanceResponse>> createForResident(
            @Valid @RequestBody CreateMaintenanceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Complaint submitted", maintenanceService.createForResident(request)));
    }

    @PatchMapping("/{requestId}/status")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<MaintenanceResponse> updateStatus(
            @PathVariable UUID requestId,
            @Valid @RequestBody UpdateMaintenanceStatusRequest request
    ) {
        return ApiResponse.ok("Complaint status updated", maintenanceService.updateStatus(requestId, request));
    }
}
