package com.rentease.property;

import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.property.dto.PropertyRequest;
import com.rentease.property.dto.PropertyResponse;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Tenant-scoped management of PG and hostel properties.
 */
@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final AuditService auditService;

    public PropertyService(PropertyRepository propertyRepository, AuditService auditService) {
        this.propertyRepository = propertyRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listProperties() {
        UUID orgId = TenantContext.requireOrganizationId();
        return propertyRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PropertyResponse createProperty(PropertyRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        Property property = propertyRepository.save(new Property(
                orgId,
                request.name().trim(),
                request.address().trim(),
                request.city().trim(),
                request.propertyType()
        ));
        auditService.record("PROPERTY_CREATED", "PROPERTY", property.getId(),
                "Created property " + property.getName());
        return toResponse(property);
    }

    @Transactional
    public PropertyResponse updateProperty(UUID propertyId, PropertyRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        Property property = propertyRepository.findByIdAndOrganizationId(propertyId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        property.setName(request.name().trim());
        property.setAddress(request.address().trim());
        property.setCity(request.city().trim());
        property.setPropertyType(request.propertyType());

        Property saved = propertyRepository.save(property);
        auditService.record("PROPERTY_UPDATED", "PROPERTY", saved.getId(),
                "Updated property " + saved.getName());
        return toResponse(saved);
    }

    @Transactional
    public PropertyResponse toggleActive(UUID propertyId) {
        UUID orgId = TenantContext.requireOrganizationId();
        Property property = propertyRepository.findByIdAndOrganizationId(propertyId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        property.setActive(!property.isActive());
        Property saved = propertyRepository.save(property);
        auditService.record("PROPERTY_STATUS_CHANGED", "PROPERTY", saved.getId(),
                "Set property active=" + saved.isActive());
        return toResponse(saved);
    }

    private PropertyResponse toResponse(Property property) {
        return new PropertyResponse(
                property.getId(),
                property.getName(),
                property.getAddress(),
                property.getCity(),
                property.getPropertyType(),
                property.isActive()
        );
    }
}
