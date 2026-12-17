package com.rentease.allocation;

import com.rentease.allocation.dto.AllocationResponse;
import com.rentease.allocation.dto.CheckoutRequest;
import com.rentease.allocation.dto.CreateAllocationRequest;
import com.rentease.allocation.dto.NoticeRequest;
import com.rentease.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Bed allocation and checkout endpoints.
 */
@RestController
@RequestMapping("/api/allocations")
@PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
public class AllocationController {

    private final AllocationService allocationService;

    public AllocationController(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @GetMapping
    public ApiResponse<List<AllocationResponse>> list(@RequestParam(required = false) AllocationStatus status) {
        return ApiResponse.ok(allocationService.listAllocations(status));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AllocationResponse>> allocate(@Valid @RequestBody CreateAllocationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Bed allocated successfully", allocationService.allocateBed(request)));
    }

    @PostMapping("/{allocationId}/notice")
    public ApiResponse<AllocationResponse> giveNotice(
            @PathVariable UUID allocationId,
            @Valid @RequestBody NoticeRequest request
    ) {
        return ApiResponse.ok("Move-out notice recorded", allocationService.giveNotice(allocationId, request));
    }

    @PostMapping("/{allocationId}/checkout")
    public ApiResponse<AllocationResponse> checkout(
            @PathVariable UUID allocationId,
            @Valid @RequestBody CheckoutRequest request
    ) {
        return ApiResponse.ok("Resident checked out successfully", allocationService.checkout(allocationId, request));
    }
}
