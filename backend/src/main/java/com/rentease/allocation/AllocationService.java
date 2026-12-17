package com.rentease.allocation;

import com.rentease.allocation.dto.AllocationResponse;
import com.rentease.allocation.dto.CheckoutRequest;
import com.rentease.allocation.dto.CreateAllocationRequest;
import com.rentease.allocation.dto.NoticeRequest;
import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ConflictException;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.property.Property;
import com.rentease.property.PropertyRepository;
import com.rentease.resident.Resident;
import com.rentease.resident.ResidentRepository;
import com.rentease.resident.ResidentStatus;
import com.rentease.room.Bed;
import com.rentease.room.BedRepository;
import com.rentease.room.BedStatus;
import com.rentease.room.Room;
import com.rentease.room.RoomRepository;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Handles atomic bed allocation, notice period tracking, and resident checkout with deposit settlement.
 */
@Service
public class AllocationService {

    private final AllocationRepository allocationRepository;
    private final ResidentRepository residentRepository;
    private final BedRepository bedRepository;
    private final RoomRepository roomRepository;
    private final PropertyRepository propertyRepository;
    private final AuditService auditService;

    public AllocationService(
            AllocationRepository allocationRepository,
            ResidentRepository residentRepository,
            BedRepository bedRepository,
            RoomRepository roomRepository,
            PropertyRepository propertyRepository,
            AuditService auditService
    ) {
        this.allocationRepository = allocationRepository;
        this.residentRepository = residentRepository;
        this.bedRepository = bedRepository;
        this.roomRepository = roomRepository;
        this.propertyRepository = propertyRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<AllocationResponse> listAllocations(AllocationStatus status) {
        UUID orgId = TenantContext.requireOrganizationId();
        List<Allocation> allocations = status != null
                ? allocationRepository.findByOrganizationIdAndStatusOrderByCreatedAtDesc(orgId, status)
                : allocationRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);

        Map<UUID, Resident> residents = residentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Resident::getId, Function.identity()));
        Map<UUID, Property> properties = propertyRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Property::getId, Function.identity()));
        Map<UUID, Room> rooms = roomRepository.findByOrganizationIdOrderByRoomNumberAsc(orgId)
                .stream().collect(Collectors.toMap(Room::getId, Function.identity()));
        Map<UUID, Bed> beds = bedRepository.findByOrganizationIdOrderByBedCodeAsc(orgId)
                .stream().collect(Collectors.toMap(Bed::getId, Function.identity()));

        return allocations.stream().map(a -> toResponse(
                a,
                residents.get(a.getResidentId()),
                properties.get(a.getPropertyId()),
                rooms.get(a.getRoomId()),
                beds.get(a.getBedId())
        )).toList();
    }

    @Transactional
    public AllocationResponse allocateBed(CreateAllocationRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();

        Resident resident = residentRepository.findByIdAndOrganizationId(request.residentId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));

        Bed bed = bedRepository.findByIdAndOrganizationIdForUpdate(request.bedId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found"));

        if (bed.getStatus() != BedStatus.AVAILABLE
                || allocationRepository.existsByBedIdAndStatus(bed.getId(), AllocationStatus.ACTIVE)) {
            throw new ConflictException("Selected bed is not available");
        }

        if (allocationRepository.existsByResidentIdAndStatus(resident.getId(), AllocationStatus.ACTIVE)) {
            throw new ConflictException("Resident already has an active bed allocation");
        }

        Room room = roomRepository.findByIdAndOrganizationId(bed.getRoomId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        Property property = propertyRepository.findByIdAndOrganizationId(room.getPropertyId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        bed.setStatus(BedStatus.OCCUPIED);
        bedRepository.save(bed);

        resident.setStatus(ResidentStatus.ACTIVE);
        residentRepository.save(resident);

        Allocation saved = allocationRepository.save(new Allocation(
                orgId,
                property.getId(),
                room.getId(),
                bed.getId(),
                resident.getId(),
                request.monthlyRent().setScale(2, RoundingMode.HALF_UP),
                request.securityDeposit().setScale(2, RoundingMode.HALF_UP),
                request.checkInDate()
        ));

        auditService.record("ALLOCATION_CREATED", "ALLOCATION", saved.getId(),
                "Allocated " + resident.getFullName() + " to Room " + room.getRoomNumber() + " Bed " + bed.getBedCode());

        return toResponse(saved, resident, property, room, bed);
    }

    @Transactional
    public AllocationResponse giveNotice(UUID allocationId, NoticeRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        Allocation allocation = allocationRepository.findByIdAndOrganizationId(allocationId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));

        if (allocation.getStatus() != AllocationStatus.ACTIVE) {
            throw new ConflictException("Can only mark notice on an active allocation");
        }
        if (request.expectedCheckoutDate().isBefore(allocation.getCheckInDate())) {
            throw new IllegalArgumentException("Expected checkout date cannot be before check-in date");
        }

        allocation.setNoticeDate(LocalDate.now());
        allocation.setExpectedCheckoutDate(request.expectedCheckoutDate());
        Allocation saved = allocationRepository.save(allocation);

        Resident resident = residentRepository.findByIdAndOrganizationId(saved.getResidentId(), orgId).orElse(null);
        Property property = propertyRepository.findByIdAndOrganizationId(saved.getPropertyId(), orgId).orElse(null);
        Room room = roomRepository.findByIdAndOrganizationId(saved.getRoomId(), orgId).orElse(null);
        Bed bed = bedRepository.findByIdAndOrganizationId(saved.getBedId(), orgId).orElse(null);

        auditService.record("ALLOCATION_NOTICE_GIVEN", "ALLOCATION", saved.getId(),
                "Marked move-out notice for " + (resident != null ? resident.getFullName() : "resident")
                        + " (expected " + request.expectedCheckoutDate() + ")");

        return toResponse(saved, resident, property, room, bed);
    }

    @Transactional
    public AllocationResponse checkout(UUID allocationId, CheckoutRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();

        Allocation allocation = allocationRepository.findByIdAndOrganizationId(allocationId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));

        if (allocation.getStatus() != AllocationStatus.ACTIVE) {
            throw new ConflictException("Allocation is already ended");
        }
        if (request.checkOutDate().isBefore(allocation.getCheckInDate())) {
            throw new IllegalArgumentException("Check-out date cannot be before check-in date");
        }

        BigDecimal deduction = request.deductionAmount() != null
                ? request.deductionAmount().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (deduction.compareTo(allocation.getSecurityDeposit()) > 0) {
            throw new IllegalArgumentException("Deduction amount cannot exceed security deposit");
        }
        BigDecimal refund = allocation.getSecurityDeposit().subtract(deduction);

        Bed bed = bedRepository.findByIdAndOrganizationIdForUpdate(allocation.getBedId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found"));
        Resident resident = residentRepository.findByIdAndOrganizationId(allocation.getResidentId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
        Room room = roomRepository.findByIdAndOrganizationId(allocation.getRoomId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        Property property = propertyRepository.findByIdAndOrganizationId(allocation.getPropertyId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        allocation.setCheckOutDate(request.checkOutDate());
        allocation.setDeductionAmount(deduction);
        allocation.setRefundAmount(refund);
        allocation.setSettlementNotes(request.settlementNotes() != null && !request.settlementNotes().isBlank()
                ? request.settlementNotes().trim()
                : null);
        allocation.setStatus(AllocationStatus.ENDED);
        Allocation saved = allocationRepository.save(allocation);

        bed.setStatus(BedStatus.AVAILABLE);
        bedRepository.save(bed);

        resident.setStatus(ResidentStatus.CHECKED_OUT);
        residentRepository.save(resident);

        auditService.record("ALLOCATION_ENDED", "ALLOCATION", saved.getId(),
                "Checked out " + resident.getFullName() + " (Deposit refund: INR " + refund.toPlainString() + ")");

        return toResponse(saved, resident, property, room, bed);
    }

    private AllocationResponse toResponse(
            Allocation a,
            Resident resident,
            Property property,
            Room room,
            Bed bed
    ) {
        return new AllocationResponse(
                a.getId(),
                a.getResidentId(),
                resident != null ? resident.getFullName() : "Resident",
                a.getPropertyId(),
                property != null ? property.getName() : "Property",
                a.getRoomId(),
                room != null ? room.getRoomNumber() : "-",
                a.getBedId(),
                bed != null ? bed.getBedCode() : "-",
                a.getMonthlyRent(),
                a.getSecurityDeposit(),
                a.getCheckInDate(),
                a.getNoticeDate(),
                a.getExpectedCheckoutDate(),
                a.getCheckOutDate(),
                a.getDeductionAmount(),
                a.getRefundAmount(),
                a.getSettlementNotes(),
                a.getStatus()
        );
    }
}
