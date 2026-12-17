package com.rentease.maintenance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, UUID> {
    List<MaintenanceRequest> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    List<MaintenanceRequest> findByOrganizationIdAndResidentIdOrderByCreatedAtDesc(
            UUID organizationId,
            UUID residentId
    );

    Optional<MaintenanceRequest> findByIdAndOrganizationId(UUID id, UUID organizationId);

    long countByOrganizationIdAndStatusIn(UUID organizationId, List<MaintenanceStatus> statuses);
}
