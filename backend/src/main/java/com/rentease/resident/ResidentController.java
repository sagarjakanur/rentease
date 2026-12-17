package com.rentease.resident;

import com.rentease.common.api.ApiResponse;
import com.rentease.resident.dto.CreateResidentRequest;
import com.rentease.resident.dto.ResidentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Resident onboarding, directory, and resident self-profile endpoints.
 */
@RestController
@RequestMapping("/api/residents")
public class ResidentController {

    private final ResidentService residentService;

    public ResidentController(ResidentService residentService) {
        this.residentService = residentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<List<ResidentResponse>> list() {
        return ApiResponse.ok(residentService.listResidents());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('RESIDENT')")
    public ApiResponse<ResidentResponse> me() {
        return ApiResponse.ok(residentService.getCurrentResidentProfile());
    }

    @GetMapping("/{residentId}")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<ResidentResponse> get(@PathVariable UUID residentId) {
        return ApiResponse.ok(residentService.getResident(residentId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<ApiResponse<ResidentResponse>> create(
            @Valid @RequestBody CreateResidentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Resident added successfully", residentService.createResident(request)));
    }
}
