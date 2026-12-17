package com.rentease.room;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BedRepository extends JpaRepository<Bed, UUID> {
    List<Bed> findByOrganizationIdOrderByBedCodeAsc(UUID organizationId);

    List<Bed> findByOrganizationIdAndRoomIdOrderByBedCodeAsc(UUID organizationId, UUID roomId);

    Optional<Bed> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByRoomIdAndBedCodeIgnoreCase(UUID roomId, String bedCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Bed b WHERE b.id = :id AND b.organizationId = :orgId")
    Optional<Bed> findByIdAndOrganizationIdForUpdate(@Param("id") UUID id, @Param("orgId") UUID orgId);

    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, BedStatus status);
}
