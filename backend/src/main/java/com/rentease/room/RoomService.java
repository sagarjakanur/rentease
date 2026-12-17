package com.rentease.room;

import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ConflictException;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.property.Property;
import com.rentease.property.PropertyRepository;
import com.rentease.room.dto.BedCreateRequest;
import com.rentease.room.dto.BedResponse;
import com.rentease.room.dto.RoomRequest;
import com.rentease.room.dto.RoomResponse;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Tenant-scoped room and bed management.
 */
@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final PropertyRepository propertyRepository;
    private final AuditService auditService;

    public RoomService(
            RoomRepository roomRepository,
            BedRepository bedRepository,
            PropertyRepository propertyRepository,
            AuditService auditService
    ) {
        this.roomRepository = roomRepository;
        this.bedRepository = bedRepository;
        this.propertyRepository = propertyRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> listRooms(UUID propertyId) {
        UUID orgId = TenantContext.requireOrganizationId();

        List<Room> rooms = propertyId != null
                ? roomRepository.findByOrganizationIdAndPropertyIdOrderByRoomNumberAsc(orgId, propertyId)
                : roomRepository.findByOrganizationIdOrderByRoomNumberAsc(orgId);

        Map<UUID, String> propertyNames = propertyRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream()
                .collect(Collectors.toMap(Property::getId, Property::getName));

        Map<UUID, List<BedResponse>> bedsByRoom = bedRepository.findByOrganizationIdOrderByBedCodeAsc(orgId)
                .stream()
                .map(this::toBedResponse)
                .collect(Collectors.groupingBy(BedResponse::roomId));

        return rooms.stream()
                .map(room -> new RoomResponse(
                        room.getId(),
                        room.getPropertyId(),
                        propertyNames.getOrDefault(room.getPropertyId(), "Property"),
                        room.getRoomNumber(),
                        room.getFloor(),
                        room.getSharingCapacity(),
                        room.getBaseRent(),
                        bedsByRoom.getOrDefault(room.getId(), List.of())
                ))
                .toList();
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        Property property = propertyRepository.findByIdAndOrganizationId(request.propertyId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        String roomNumber = request.roomNumber().trim();
        if (roomRepository.existsByPropertyIdAndRoomNumberIgnoreCase(property.getId(), roomNumber)) {
            throw new ConflictException("Room number already exists in this property");
        }

        Room room = roomRepository.save(new Room(
                orgId,
                property.getId(),
                roomNumber,
                request.floor(),
                request.sharingCapacity(),
                request.baseRent().setScale(2, RoundingMode.HALF_UP)
        ));

        if (request.autoCreateBeds()) {
            for (int i = 1; i <= request.sharingCapacity(); i++) {
                bedRepository.save(new Bed(orgId, room.getId(), "B" + i));
            }
        }

        auditService.record("ROOM_CREATED", "ROOM", room.getId(),
                "Created room " + room.getRoomNumber() + " in " + property.getName());

        List<BedResponse> beds = bedRepository.findByOrganizationIdAndRoomIdOrderByBedCodeAsc(orgId, room.getId())
                .stream()
                .map(this::toBedResponse)
                .toList();

        return new RoomResponse(
                room.getId(),
                room.getPropertyId(),
                property.getName(),
                room.getRoomNumber(),
                room.getFloor(),
                room.getSharingCapacity(),
                room.getBaseRent(),
                beds
        );
    }

    @Transactional
    public BedResponse addBed(UUID roomId, BedCreateRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        Room room = roomRepository.findByIdAndOrganizationId(roomId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        String bedCode = request.bedCode().trim().toUpperCase();
        if (bedRepository.existsByRoomIdAndBedCodeIgnoreCase(room.getId(), bedCode)) {
            throw new ConflictException("Bed code already exists in this room");
        }

        Bed bed = bedRepository.save(new Bed(orgId, room.getId(), bedCode));
        auditService.record("BED_CREATED", "BED", bed.getId(),
                "Added bed " + bed.getBedCode() + " to room " + room.getRoomNumber());
        return toBedResponse(bed);
    }

    @Transactional
    public BedResponse updateBedStatus(UUID bedId, BedStatus newStatus) {
        UUID orgId = TenantContext.requireOrganizationId();
        Bed bed = bedRepository.findByIdAndOrganizationId(bedId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found"));

        if (bed.getStatus() == BedStatus.OCCUPIED && newStatus != BedStatus.OCCUPIED) {
            throw new IllegalArgumentException("Occupied bed cannot be changed manually; check out the resident first");
        }
        if (newStatus == BedStatus.OCCUPIED && bed.getStatus() != BedStatus.OCCUPIED) {
            throw new IllegalArgumentException("Use resident bed allocation to mark a bed as occupied");
        }

        bed.setStatus(newStatus);
        Bed saved = bedRepository.save(bed);
        auditService.record("BED_STATUS_UPDATED", "BED", saved.getId(),
                "Updated bed " + saved.getBedCode() + " status to " + newStatus);
        return toBedResponse(saved);
    }

    private BedResponse toBedResponse(Bed bed) {
        return new BedResponse(bed.getId(), bed.getRoomId(), bed.getBedCode(), bed.getStatus());
    }
}
