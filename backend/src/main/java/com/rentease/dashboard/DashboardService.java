package com.rentease.dashboard;

import com.rentease.allocation.Allocation;
import com.rentease.allocation.AllocationRepository;
import com.rentease.dashboard.dto.DashboardSummaryResponse;
import com.rentease.dashboard.dto.ReportsResponse;
import com.rentease.expense.Expense;
import com.rentease.expense.ExpenseRepository;
import com.rentease.maintenance.MaintenanceRequestRepository;
import com.rentease.maintenance.MaintenanceStatus;
import com.rentease.payment.Payment;
import com.rentease.payment.PaymentRepository;
import com.rentease.rent.RentInvoice;
import com.rentease.rent.RentInvoiceRepository;
import com.rentease.resident.Resident;
import com.rentease.resident.ResidentRepository;
import com.rentease.room.BedRepository;
import com.rentease.room.BedStatus;
import com.rentease.room.Room;
import com.rentease.room.RoomRepository;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Aggregates live occupancy, rent collection, and financial report metrics per organization.
 */
@Service
public class DashboardService {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final BedRepository bedRepository;
    private final RoomRepository roomRepository;
    private final ResidentRepository residentRepository;
    private final AllocationRepository allocationRepository;
    private final RentInvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final ExpenseRepository expenseRepository;
    private final MaintenanceRequestRepository maintenanceRepository;

    public DashboardService(
            BedRepository bedRepository,
            RoomRepository roomRepository,
            ResidentRepository residentRepository,
            AllocationRepository allocationRepository,
            RentInvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            ExpenseRepository expenseRepository,
            MaintenanceRequestRepository maintenanceRepository
    ) {
        this.bedRepository = bedRepository;
        this.roomRepository = roomRepository;
        this.residentRepository = residentRepository;
        this.allocationRepository = allocationRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.expenseRepository = expenseRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        UUID orgId = TenantContext.requireOrganizationId();

        long totalBeds = bedRepository.countByOrganizationId(orgId);
        long occupiedBeds = bedRepository.countByOrganizationIdAndStatus(orgId, BedStatus.OCCUPIED);
        long availableBeds = bedRepository.countByOrganizationIdAndStatus(orgId, BedStatus.AVAILABLE);
        long openComplaints = maintenanceRepository.countByOrganizationIdAndStatusIn(
                orgId, List.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS));

        String currentMonth = YearMonth.now().format(MONTH_FMT);
        List<RentInvoice> allInvoices = invoiceRepository
                .findByOrganizationIdOrderByBillingMonthDescCreatedAtDesc(orgId);

        BigDecimal currentMonthBilled = BigDecimal.ZERO;
        BigDecimal currentMonthCollected = BigDecimal.ZERO;
        BigDecimal totalPendingRent = BigDecimal.ZERO;

        List<RentInvoice> pendingInvoices = new ArrayList<>();
        for (RentInvoice inv : allInvoices) {
            BigDecimal balance = inv.getAmountDue().subtract(inv.getAmountPaid()).max(BigDecimal.ZERO);
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                totalPendingRent = totalPendingRent.add(balance);
                pendingInvoices.add(inv);
            }
            if (currentMonth.equals(inv.getBillingMonth())) {
                currentMonthBilled = currentMonthBilled.add(inv.getAmountDue());
                currentMonthCollected = currentMonthCollected.add(inv.getAmountPaid());
            }
        }

        int collectionPct = currentMonthBilled.compareTo(BigDecimal.ZERO) > 0
                ? currentMonthCollected
                .multiply(BigDecimal.valueOf(100))
                .divide(currentMonthBilled, 0, RoundingMode.HALF_UP)
                .intValue()
                : 0;

        Map<UUID, Resident> residents = residentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Resident::getId, Function.identity()));
        Map<UUID, Allocation> allocations = allocationRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Allocation::getId, Function.identity()));
        Map<UUID, Room> rooms = roomRepository.findByOrganizationIdOrderByRoomNumberAsc(orgId)
                .stream().collect(Collectors.toMap(Room::getId, Function.identity()));

        List<DashboardSummaryResponse.PendingPaymentSummary> topPending = pendingInvoices.stream()
                .limit(5)
                .map(inv -> {
                    Resident res = residents.get(inv.getResidentId());
                    Allocation alloc = allocations.get(inv.getAllocationId());
                    Room room = alloc != null ? rooms.get(alloc.getRoomId()) : null;
                    BigDecimal balance = inv.getAmountDue().subtract(inv.getAmountPaid()).max(BigDecimal.ZERO);
                    return new DashboardSummaryResponse.PendingPaymentSummary(
                            inv.getId(),
                            inv.getResidentId(),
                            res != null ? res.getFullName() : "Resident",
                            room != null ? "Room " + room.getRoomNumber() : "Room -",
                            inv.getBillingMonth(),
                            balance
                    );
                })
                .toList();

        return new DashboardSummaryResponse(
                totalBeds,
                occupiedBeds,
                availableBeds,
                openComplaints,
                currentMonth,
                currentMonthBilled,
                currentMonthCollected,
                Math.min(100, collectionPct),
                totalPendingRent,
                topPending
        );
    }

    @Transactional(readOnly = true)
    public ReportsResponse getReports() {
        UUID orgId = TenantContext.requireOrganizationId();

        long totalBeds = bedRepository.countByOrganizationId(orgId);
        long occupiedBeds = bedRepository.countByOrganizationIdAndStatus(orgId, BedStatus.OCCUPIED);
        int occupancyPct = totalBeds > 0 ? (int) Math.round((occupiedBeds * 100.0) / totalBeds) : 0;

        List<Payment> payments = paymentRepository.findByOrganizationIdOrderByPaymentDateDescCreatedAtDesc(orgId);
        List<Expense> expenses = expenseRepository.findByOrganizationIdOrderByExpenseDateDescCreatedAtDesc(orgId);

        Map<String, BigDecimal> collectedByMonth = payments.stream().collect(Collectors.groupingBy(
                p -> YearMonth.from(p.getPaymentDate()).format(MONTH_FMT),
                Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)
        ));
        Map<String, BigDecimal> expensesByMonth = expenses.stream().collect(Collectors.groupingBy(
                e -> YearMonth.from(e.getExpenseDate()).format(MONTH_FMT),
                Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
        ));

        TreeSet<String> allMonths = new TreeSet<>();
        allMonths.addAll(collectedByMonth.keySet());
        allMonths.addAll(expensesByMonth.keySet());
        if (allMonths.isEmpty()) {
            allMonths.add(YearMonth.now().format(MONTH_FMT));
        }

        List<ReportsResponse.MonthlyFinancialPoint> series = allMonths.stream()
                .map(month -> new ReportsResponse.MonthlyFinancialPoint(
                        month,
                        collectedByMonth.getOrDefault(month, BigDecimal.ZERO),
                        expensesByMonth.getOrDefault(month, BigDecimal.ZERO)
                ))
                .toList();

        BigDecimal totalCollected = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ReportsResponse(
                totalCollected,
                totalExpenses,
                totalCollected.subtract(totalExpenses),
                occupancyPct,
                series
        );
    }
}
