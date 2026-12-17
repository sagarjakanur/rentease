package com.rentease.property;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyRepository extends JpaRepository<Property, UUID> {
    List<Property> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    Optional<Property> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
