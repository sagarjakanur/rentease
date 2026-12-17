package com.rentease.allocation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AllocationRepository extends JpaRepository<Allocation, UUID> {
    List<Allocation> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    List<Allocation> findByOrganizationIdAndStatusOrderByCreatedAtDesc(UUID organizationId, AllocationStatus status);

    Optional<Allocation> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<Allocation> findFirstByResidentIdAndOrganizationIdAndStatus(
            UUID residentId,
            UUID organizationId,
            AllocationStatus status
    );

    boolean existsByBedIdAndStatus(UUID bedId, AllocationStatus status);

    boolean existsByResidentIdAndStatus(UUID residentId, AllocationStatus status);
}
