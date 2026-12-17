package com.rentease.resident;

import com.rentease.allocation.Allocation;
import com.rentease.allocation.AllocationRepository;
import com.rentease.allocation.AllocationStatus;
import com.rentease.auth.User;
import com.rentease.auth.UserRepository;
import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ConflictException;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.organization.OrganizationMember;
import com.rentease.organization.OrganizationMemberRepository;
import com.rentease.organization.OrganizationRole;
import com.rentease.property.Property;
import com.rentease.property.PropertyRepository;
import com.rentease.resident.dto.CreateResidentRequest;
import com.rentease.resident.dto.ResidentResponse;
import com.rentease.room.Bed;
import com.rentease.room.BedRepository;
import com.rentease.room.Room;
import com.rentease.room.RoomRepository;
import com.rentease.security.TenantContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Manages resident onboarding, portal login creation, and tenant-scoped directory queries.
 */
@Service
public class ResidentService {

    private final ResidentRepository residentRepository;
    private final AllocationRepository allocationRepository;
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final UserRepository userRepository;
    private final OrganizationMemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public ResidentService(
            ResidentRepository residentRepository,
            AllocationRepository allocationRepository,
            PropertyRepository propertyRepository,
            RoomRepository roomRepository,
            BedRepository bedRepository,
            UserRepository userRepository,
            OrganizationMemberRepository memberRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService
    ) {
        this.residentRepository = residentRepository;
        this.allocationRepository = allocationRepository;
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.bedRepository = bedRepository;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ResidentResponse> listResidents() {
        UUID orgId = TenantContext.requireOrganizationId();
        List<Resident> residents = residentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        return enrichResidents(orgId, residents);
    }

    @Transactional(readOnly = true)
    public ResidentResponse getResident(UUID residentId) {
        UUID orgId = TenantContext.requireOrganizationId();
        Resident resident = residentRepository.findByIdAndOrganizationId(residentId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
        return enrichResidents(orgId, List.of(resident)).getFirst();
    }

    @Transactional(readOnly = true)
    public ResidentResponse getCurrentResidentProfile() {
        UUID orgId = TenantContext.requireOrganizationId();
        UUID userId = TenantContext.requireUserId();
        Resident resident = residentRepository.findByUserIdAndOrganizationId(userId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found"));
        return enrichResidents(orgId, List.of(resident)).getFirst();
    }

    @Transactional
    public ResidentResponse createResident(CreateResidentRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        String phone = request.phone().trim();
        String email = trimOrNull(request.email());
        if (email != null) {
            email = email.toLowerCase(Locale.ROOT);
        }

        if (residentRepository.existsByOrganizationIdAndPhone(orgId, phone)) {
            throw new ConflictException("A resident with this mobile number already exists in your PG");
        }

        UUID userId = null;
        if (request.createPortalAccount()) {
            if (email == null) {
                throw new IllegalArgumentException("Email is required to create a resident portal login");
            }
            if (request.portalPassword() == null || request.portalPassword().length() < 8) {
                throw new IllegalArgumentException("Portal password must be at least 8 characters");
            }
            if (userRepository.existsByEmailIgnoreCase(email)) {
                throw new ConflictException("A user account with this email already exists");
            }
            if (userRepository.existsByPhone(phone)) {
                throw new ConflictException("A user account with this mobile number already exists");
            }

            User portalUser = userRepository.save(new User(
                    request.fullName().trim(),
                    email,
                    phone,
                    passwordEncoder.encode(request.portalPassword())
            ));
            memberRepository.save(new OrganizationMember(orgId, portalUser.getId(), OrganizationRole.RESIDENT));
            userId = portalUser.getId();
        }

        Resident resident = residentRepository.save(new Resident(
                orgId,
                userId,
                request.fullName().trim(),
                phone,
                email,
                trimOrNull(request.emergencyContact()),
                trimOrNull(request.idProofType()),
                trimOrNull(request.idProofReference())
        ));

        auditService.record("RESIDENT_CREATED", "RESIDENT", resident.getId(),
                "Onboarded resident " + resident.getFullName());

        return enrichResidents(orgId, List.of(resident)).getFirst();
    }

    private List<ResidentResponse> enrichResidents(UUID orgId, List<Resident> residents) {
        if (residents.isEmpty()) {
            return List.of();
        }

        Map<UUID, Allocation> allAllocations = allocationRepository
                .findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream()
                .collect(Collectors.toMap(Allocation::getResidentId, Function.identity(), (a, b) -> a));

        Map<UUID, Allocation> activeAllocations = allocationRepository
                .findByOrganizationIdAndStatusOrderByCreatedAtDesc(orgId, AllocationStatus.ACTIVE)
                .stream()
                .collect(Collectors.toMap(Allocation::getResidentId, Function.identity(), (a, b) -> a));

        Map<UUID, Property> properties = propertyRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream()
                .collect(Collectors.toMap(Property::getId, Function.identity()));
        Map<UUID, Room> rooms = roomRepository.findByOrganizationIdOrderByRoomNumberAsc(orgId)
                .stream()
                .collect(Collectors.toMap(Room::getId, Function.identity()));
        Map<UUID, Bed> beds = bedRepository.findByOrganizationIdOrderByBedCodeAsc(orgId)
                .stream()
                .collect(Collectors.toMap(Bed::getId, Function.identity()));

        return residents.stream().map(resident -> {
            Allocation alloc = activeAllocations.get(resident.getId());
            Allocation latestEnded = alloc == null ? allAllocations.get(resident.getId()) : null;
            Property prop = alloc != null ? properties.get(alloc.getPropertyId()) : null;
            Room room = alloc != null ? rooms.get(alloc.getRoomId()) : null;
            Bed bed = alloc != null ? beds.get(alloc.getBedId()) : null;

            return new ResidentResponse(
                    resident.getId(),
                    resident.getFullName(),
                    resident.getPhone(),
                    resident.getEmail(),
                    resident.getEmergencyContact(),
                    resident.getIdProofType(),
                    resident.getIdProofReference(),
                    resident.getStatus(),
                    resident.getUserId() != null,
                    alloc != null ? alloc.getId() : null,
                    alloc != null ? alloc.getBedId() : null,
                    prop != null ? prop.getName() : null,
                    room != null ? room.getRoomNumber() : null,
                    bed != null ? bed.getBedCode() : null,
                    alloc != null ? alloc.getMonthlyRent() : null,
                    alloc != null ? alloc.getSecurityDeposit() : null,
                    alloc != null ? alloc.getCheckInDate() : null,
                    alloc != null ? alloc.getNoticeDate() : null,
                    alloc != null ? alloc.getExpectedCheckoutDate() : null,
                    latestEnded != null ? latestEnded.getRefundAmount() : null,
                    latestEnded != null ? latestEnded.getCheckOutDate() : null
            );
        }).toList();
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
