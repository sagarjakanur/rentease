package com.rentease.property;

import com.rentease.common.api.ApiResponse;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.property.dto.PropertyResponse;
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
 * Property CRUD endpoints for PG owners and managers.
 */
@RestController
@RequestMapping("/api/properties")
@PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping
    public ApiResponse<List<PropertyResponse>> list() {
        return ApiResponse.ok(propertyService.listProperties());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PropertyResponse>> create(@Valid @RequestBody PropertyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Property created", propertyService.createProperty(request)));
    }

    @PutMapping("/{propertyId}")
    public ApiResponse<PropertyResponse> update(
            @PathVariable UUID propertyId,
            @Valid @RequestBody PropertyRequest request
    ) {
        return ApiResponse.ok("Property updated", propertyService.updateProperty(propertyId, request));
    }

    @PatchMapping("/{propertyId}/toggle-active")
    public ApiResponse<PropertyResponse> toggleActive(@PathVariable UUID propertyId) {
        return ApiResponse.ok("Property status updated", propertyService.toggleActive(propertyId));
    }
}
