package com.rentease.resident;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResidentRepository extends JpaRepository<Resident, UUID> {
    List<Resident> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    Optional<Resident> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<Resident> findByUserIdAndOrganizationId(UUID userId, UUID organizationId);

    boolean existsByOrganizationIdAndPhone(UUID organizationId, String phone);
}
