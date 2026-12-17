package com.rentease.rent;

import com.rentease.allocation.Allocation;
import com.rentease.allocation.AllocationRepository;
import com.rentease.allocation.AllocationStatus;
import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.common.notification.NotificationService;
import com.rentease.organization.Organization;
import com.rentease.organization.OrganizationRepository;
import com.rentease.property.Property;
import com.rentease.property.PropertyRepository;
import com.rentease.rent.dto.GenerateRentInvoicesRequest;
import com.rentease.rent.dto.GenerateRentInvoicesResult;
import com.rentease.rent.dto.RentInvoiceResponse;
import com.rentease.resident.Resident;
import com.rentease.resident.ResidentRepository;
import com.rentease.room.Bed;
import com.rentease.room.BedRepository;
import com.rentease.room.Room;
import com.rentease.room.RoomRepository;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Idempotent monthly rent invoice generation and tenant/resident invoice queries.
 */
@Service
public class RentService {

    private final RentInvoiceRepository invoiceRepository;
    private final AllocationRepository allocationRepository;
    private final ResidentRepository residentRepository;
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final OrganizationRepository organizationRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public RentService(
            RentInvoiceRepository invoiceRepository,
            AllocationRepository allocationRepository,
            ResidentRepository residentRepository,
            PropertyRepository propertyRepository,
            RoomRepository roomRepository,
            BedRepository bedRepository,
            OrganizationRepository organizationRepository,
            AuditService auditService,
            NotificationService notificationService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.allocationRepository = allocationRepository;
        this.residentRepository = residentRepository;
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.bedRepository = bedRepository;
        this.organizationRepository = organizationRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional
    public GenerateRentInvoicesResult generateMonthlyInvoices(GenerateRentInvoicesRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        List<Allocation> activeAllocations = allocationRepository
                .findByOrganizationIdAndStatusOrderByCreatedAtDesc(orgId, AllocationStatus.ACTIVE);

        int created = 0;
        int skipped = 0;
        List<RentInvoice> createdEntities = new ArrayList<>();

        for (Allocation allocation : activeAllocations) {
            if (invoiceRepository.existsByAllocationIdAndBillingMonth(allocation.getId(), request.billingMonth())) {
                skipped++;
                continue;
            }
            RentInvoice invoice = new RentInvoice(
                    orgId,
                    allocation.getId(),
                    allocation.getResidentId(),
                    request.billingMonth(),
                    request.dueDate(),
                    allocation.getMonthlyRent()
            );
            if (request.dueDate().isBefore(LocalDate.now())) {
                invoice.setStatus(InvoiceStatus.OVERDUE);
            }
            createdEntities.add(invoiceRepository.save(invoice));
            created++;
        }

        if (created > 0) {
            auditService.record("RENT_INVOICES_GENERATED", "RENT_INVOICE", orgId,
                    "Generated " + created + " rent invoices for " + request.billingMonth());

            Map<UUID, Resident> residentsById = residentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                    .stream().collect(Collectors.toMap(Resident::getId, Function.identity()));
            for (RentInvoice inv : createdEntities) {
                Resident res = residentsById.get(inv.getResidentId());
                if (res != null && res.getUserId() != null) {
                    notificationService.notifyUser(
                            orgId,
                            res.getUserId(),
                            "Rent Invoice Ready (" + inv.getBillingMonth() + ")",
                            "Monthly rent of INR " + inv.getAmountDue().toPlainString()
                                    + " is due on " + inv.getDueDate() + "."
                    );
                }
            }
        }

        List<RentInvoiceResponse> monthInvoices = enrichInvoices(
                orgId,
                invoiceRepository.findByOrganizationIdAndBillingMonthOrderByCreatedAtDesc(orgId, request.billingMonth())
        );

        return new GenerateRentInvoicesResult(request.billingMonth(), created, skipped, monthInvoices);
    }

    @Transactional(readOnly = true)
    public List<RentInvoiceResponse> listInvoices(String billingMonth) {
        UUID orgId = TenantContext.requireOrganizationId();
        List<RentInvoice> invoices = (billingMonth != null && !billingMonth.isBlank())
                ? invoiceRepository.findByOrganizationIdAndBillingMonthOrderByCreatedAtDesc(orgId, billingMonth.trim())
                : invoiceRepository.findByOrganizationIdOrderByBillingMonthDescCreatedAtDesc(orgId);
        return enrichInvoices(orgId, invoices);
    }

    @Transactional(readOnly = true)
    public List<RentInvoiceResponse> listMyInvoices() {
        UUID orgId = TenantContext.requireOrganizationId();
        UUID userId = TenantContext.requireUserId();
        Resident resident = residentRepository.findByUserIdAndOrganizationId(userId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found"));

        List<RentInvoice> invoices = invoiceRepository
                .findByOrganizationIdAndResidentIdOrderByBillingMonthDesc(orgId, resident.getId());
        return enrichInvoices(orgId, invoices);
    }

    private List<RentInvoiceResponse> enrichInvoices(UUID orgId, List<RentInvoice> invoices) {
        if (invoices.isEmpty()) {
            return List.of();
        }

        Organization org = organizationRepository.findById(orgId).orElse(null);
        Map<UUID, Allocation> allocations = allocationRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Allocation::getId, Function.identity()));
        Map<UUID, Resident> residents = residentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Resident::getId, Function.identity()));
        Map<UUID, Property> properties = propertyRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Property::getId, Function.identity()));
        Map<UUID, Room> rooms = roomRepository.findByOrganizationIdOrderByRoomNumberAsc(orgId)
                .stream().collect(Collectors.toMap(Room::getId, Function.identity()));
        Map<UUID, Bed> beds = bedRepository.findByOrganizationIdOrderByBedCodeAsc(orgId)
                .stream().collect(Collectors.toMap(Bed::getId, Function.identity()));

        LocalDate today = LocalDate.now();

        return invoices.stream().map(inv -> {
            Allocation alloc = allocations.get(inv.getAllocationId());
            Resident res = residents.get(inv.getResidentId());
            Property prop = alloc != null ? properties.get(alloc.getPropertyId()) : null;
            Room room = alloc != null ? rooms.get(alloc.getRoomId()) : null;
            Bed bed = alloc != null ? beds.get(alloc.getBedId()) : null;

            BigDecimal balance = inv.getAmountDue().subtract(inv.getAmountPaid()).max(BigDecimal.ZERO);
            InvoiceStatus effectiveStatus = inv.getStatus();
            if (balance.compareTo(BigDecimal.ZERO) > 0
                    && inv.getDueDate().isBefore(today)
                    && effectiveStatus != InvoiceStatus.PAID) {
                effectiveStatus = InvoiceStatus.OVERDUE;
            }

            return new RentInvoiceResponse(
                    inv.getId(),
                    inv.getAllocationId(),
                    inv.getResidentId(),
                    res != null ? res.getFullName() : "Resident",
                    res != null ? res.getPhone() : "",
                    prop != null ? prop.getName() : "Property",
                    room != null ? room.getRoomNumber() : "-",
                    bed != null ? bed.getBedCode() : "-",
                    inv.getBillingMonth(),
                    inv.getDueDate(),
                    inv.getAmountDue(),
                    inv.getAmountPaid(),
                    balance,
                    effectiveStatus,
                    org != null ? org.getUpiId() : null,
                    org != null ? org.getUpiPayeeName() : null
            );
        }).toList();
    }
}
