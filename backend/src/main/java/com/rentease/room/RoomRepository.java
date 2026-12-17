package com.rentease.room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {
    List<Room> findByOrganizationIdOrderByRoomNumberAsc(UUID organizationId);

    List<Room> findByOrganizationIdAndPropertyIdOrderByRoomNumberAsc(UUID organizationId, UUID propertyId);

    Optional<Room> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByPropertyIdAndRoomNumberIgnoreCase(UUID propertyId, String roomNumber);
}
