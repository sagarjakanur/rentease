package com.rentease.maintenance;

import com.rentease.allocation.Allocation;
import com.rentease.allocation.AllocationRepository;
import com.rentease.allocation.AllocationStatus;
import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.common.notification.NotificationService;
import com.rentease.organization.OrganizationMember;
import com.rentease.organization.OrganizationMemberRepository;
import com.rentease.organization.OrganizationRole;
import com.rentease.maintenance.dto.CreateMaintenanceRequest;
import com.rentease.maintenance.dto.MaintenanceResponse;
import com.rentease.maintenance.dto.UpdateMaintenanceStatusRequest;
import com.rentease.property.Property;
import com.rentease.property.PropertyRepository;
import com.rentease.resident.Resident;
import com.rentease.resident.ResidentRepository;
import com.rentease.room.Room;
import com.rentease.room.RoomRepository;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Manages resident and staff maintenance complaints.
 */
@Service
public class MaintenanceService {

    private final MaintenanceRequestRepository maintenanceRepository;
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final ResidentRepository residentRepository;
    private final AllocationRepository allocationRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final OrganizationMemberRepository memberRepository;

    public MaintenanceService(
            MaintenanceRequestRepository maintenanceRepository,
            PropertyRepository propertyRepository,
            RoomRepository roomRepository,
            ResidentRepository residentRepository,
            AllocationRepository allocationRepository,
            AuditService auditService,
            NotificationService notificationService,
            OrganizationMemberRepository memberRepository
    ) {
        this.maintenanceRepository = maintenanceRepository;
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.residentRepository = residentRepository;
        this.allocationRepository = allocationRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> listAll() {
        UUID orgId = TenantContext.requireOrganizationId();
        return enrich(orgId, maintenanceRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> listMine() {
        UUID orgId = TenantContext.requireOrganizationId();
        UUID userId = TenantContext.requireUserId();
        Resident resident = residentRepository.findByUserIdAndOrganizationId(userId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found"));
        return enrich(orgId, maintenanceRepository
                .findByOrganizationIdAndResidentIdOrderByCreatedAtDesc(orgId, resident.getId()));
    }

    @Transactional
    public MaintenanceResponse createForStaff(CreateMaintenanceRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        if (request.propertyId() == null) {
            throw new IllegalArgumentException("Property is required");
        }
        propertyRepository.findByIdAndOrganizationId(request.propertyId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        if (request.roomId() != null) {
            roomRepository.findByIdAndOrganizationId(request.roomId(), orgId)
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        }
        if (request.residentId() != null) {
            residentRepository.findByIdAndOrganizationId(request.residentId(), orgId)
                    .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
        }

        MaintenanceRequest saved = maintenanceRepository.save(new MaintenanceRequest(
                orgId,
                request.propertyId(),
                request.roomId(),
                request.residentId(),
                request.title().trim(),
                request.description().trim(),
                request.priority()
        ));

        auditService.record("MAINTENANCE_CREATED", "MAINTENANCE_REQUEST", saved.getId(),
                "Created complaint: " + saved.getTitle());
        return enrich(orgId, List.of(saved)).getFirst();
    }

    @Transactional
    public MaintenanceResponse createForResident(CreateMaintenanceRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        UUID userId = TenantContext.requireUserId();
        Resident resident = residentRepository.findByUserIdAndOrganizationId(userId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found"));

        Allocation activeAllocation = allocationRepository
                .findFirstByResidentIdAndOrganizationIdAndStatus(resident.getId(), orgId, AllocationStatus.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("You must have an active bed allocation to submit a complaint"));

        MaintenanceRequest saved = maintenanceRepository.save(new MaintenanceRequest(
                orgId,
                activeAllocation.getPropertyId(),
                activeAllocation.getRoomId(),
                resident.getId(),
                request.title().trim(),
                request.description().trim(),
                request.priority()
        ));

        auditService.record("MAINTENANCE_CREATED", "MAINTENANCE_REQUEST", saved.getId(),
                "Resident submitted complaint: " + saved.getTitle());

        List<OrganizationMember> staff = memberRepository.findByOrganizationIdAndRoleInOrderByCreatedAtAsc(
                orgId, List.of(OrganizationRole.OWNER, OrganizationRole.MANAGER));
        for (OrganizationMember member : staff) {
            if (member.isActive()) {
                notificationService.notifyUser(
                        orgId,
                        member.getUserId(),
                        "New Complaint: " + saved.getTitle(),
                        resident.getFullName() + " reported a " + saved.getPriority() + " priority issue."
                );
            }
        }
        return enrich(orgId, List.of(saved)).getFirst();
    }

    @Transactional
    public MaintenanceResponse updateStatus(UUID requestId, UpdateMaintenanceStatusRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        MaintenanceRequest req = maintenanceRepository.findByIdAndOrganizationId(requestId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance request not found"));

        req.setStatus(request.status());
        if (request.assignedToUserId() != null) {
            req.setAssignedToUserId(request.assignedToUserId());
        }
        if (request.status() == MaintenanceStatus.RESOLVED || request.status() == MaintenanceStatus.CLOSED) {
            if (req.getResolvedAt() == null) {
                req.setResolvedAt(Instant.now());
            }
        } else {
            req.setResolvedAt(null);
        }

        MaintenanceRequest saved = maintenanceRepository.save(req);
        auditService.record("MAINTENANCE_STATUS_UPDATED", "MAINTENANCE_REQUEST", saved.getId(),
                "Updated complaint status to " + saved.getStatus());

        if (saved.getResidentId() != null) {
            residentRepository.findByIdAndOrganizationId(saved.getResidentId(), orgId)
                    .filter(res -> res.getUserId() != null)
                    .ifPresent(res -> notificationService.notifyUser(
                            orgId,
                            res.getUserId(),
                            "Complaint Updated: " + saved.getTitle(),
                            "Status is now " + saved.getStatus() + "."
                    ));
        }
        return enrich(orgId, List.of(saved)).getFirst();
    }

    private List<MaintenanceResponse> enrich(UUID orgId, List<MaintenanceRequest> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        Map<UUID, Property> properties = propertyRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Property::getId, Function.identity()));
        Map<UUID, Room> rooms = roomRepository.findByOrganizationIdOrderByRoomNumberAsc(orgId)
                .stream().collect(Collectors.toMap(Room::getId, Function.identity()));
        Map<UUID, Resident> residents = residentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Resident::getId, Function.identity()));

        return list.stream().map(m -> {
            Property p = properties.get(m.getPropertyId());
            Room r = m.getRoomId() != null ? rooms.get(m.getRoomId()) : null;
            Resident res = m.getResidentId() != null ? residents.get(m.getResidentId()) : null;
            return new MaintenanceResponse(
                    m.getId(),
                    m.getPropertyId(),
                    p != null ? p.getName() : "Property",
                    m.getRoomId(),
                    r != null ? r.getRoomNumber() : null,
                    m.getResidentId(),
                    res != null ? res.getFullName() : null,
                    m.getTitle(),
                    m.getDescription(),
                    m.getPriority(),
                    m.getStatus(),
                    m.getAssignedToUserId(),
                    m.getResolvedAt(),
                    m.getCreatedAt()
            );
        }).toList();
    }
}
