package com.rentease.payment;

import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.common.notification.NotificationService;
import com.rentease.organization.Organization;
import com.rentease.organization.OrganizationRepository;
import com.rentease.payment.dto.PaymentResponse;
import com.rentease.payment.dto.RecordPaymentRequest;
import com.rentease.rent.InvoiceStatus;
import com.rentease.rent.RentInvoice;
import com.rentease.rent.RentInvoiceRepository;
import com.rentease.resident.Resident;
import com.rentease.resident.ResidentRepository;
import com.rentease.security.AuthenticatedUser;
import com.rentease.security.TenantContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Handles manual payment verification, invoice status transitions, and PDF receipt generation.
 */
@Service
public class PaymentService {

    private static final DateTimeFormatter RECEIPT_MONTH_FMT = DateTimeFormatter.ofPattern("yyyyMM");

    private final PaymentRepository paymentRepository;
    private final RentInvoiceRepository invoiceRepository;
    private final ResidentRepository residentRepository;
    private final OrganizationRepository organizationRepository;
    private final PdfReceiptService pdfReceiptService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            RentInvoiceRepository invoiceRepository,
            ResidentRepository residentRepository,
            OrganizationRepository organizationRepository,
            PdfReceiptService pdfReceiptService,
            AuditService auditService,
            NotificationService notificationService
    ) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.residentRepository = residentRepository;
        this.organizationRepository = organizationRepository;
        this.pdfReceiptService = pdfReceiptService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional
    public PaymentResponse recordPayment(RecordPaymentRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        UUID verifierUserId = TenantContext.requireUserId();

        RentInvoice invoice = invoiceRepository.findByIdAndOrganizationIdForUpdate(request.rentInvoiceId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Rent invoice not found"));

        BigDecimal normalizedAmount = request.amount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal remaining = invoice.getAmountDue().subtract(invoice.getAmountPaid());
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invoice is already fully paid");
        }
        if (normalizedAmount.compareTo(remaining) > 0) {
            throw new IllegalArgumentException("Payment amount exceeds remaining balance due");
        }

        long nextSeq = paymentRepository.countByOrganizationId(orgId) + 1;
        String receiptNumber = "RE-" + request.paymentDate().format(RECEIPT_MONTH_FMT)
                + "-" + String.format("%04d", nextSeq);

        Payment payment = paymentRepository.save(new Payment(
                orgId,
                invoice.getId(),
                invoice.getResidentId(),
                normalizedAmount,
                request.paymentMethod(),
                trimOrNull(request.referenceNumber()),
                receiptNumber,
                request.paymentDate(),
                verifierUserId,
                trimOrNull(request.notes())
        ));

        BigDecimal newPaid = invoice.getAmountPaid().add(normalizedAmount);
        invoice.setAmountPaid(newPaid);
        invoice.setStatus(newPaid.compareTo(invoice.getAmountDue()) >= 0
                ? InvoiceStatus.PAID
                : InvoiceStatus.PARTIAL);
        invoiceRepository.save(invoice);

        Resident resident = residentRepository.findByIdAndOrganizationId(invoice.getResidentId(), orgId)
                .orElse(null);

        auditService.record("PAYMENT_VERIFIED", "PAYMENT", payment.getId(),
                "Verified " + normalizedAmount + " via " + request.paymentMethod()
                        + " (" + receiptNumber + ") for invoice " + invoice.getBillingMonth());

        if (resident != null && resident.getUserId() != null) {
            notificationService.notifyUser(
                    orgId,
                    resident.getUserId(),
                    "Payment Verified (" + receiptNumber + ")",
                    "Received INR " + normalizedAmount.toPlainString() + " for " + invoice.getBillingMonth() + "."
            );
        }

        return new PaymentResponse(
                payment.getId(),
                payment.getRentInvoiceId(),
                payment.getResidentId(),
                resident != null ? resident.getFullName() : "Resident",
                invoice.getBillingMonth(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getReferenceNumber(),
                payment.getReceiptNumber(),
                payment.getPaymentDate(),
                payment.getNotes()
        );
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listPayments() {
        UUID orgId = TenantContext.requireOrganizationId();
        List<Payment> payments = paymentRepository.findByOrganizationIdOrderByPaymentDateDescCreatedAtDesc(orgId);
        return enrichPayments(orgId, payments);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listMyPayments() {
        UUID orgId = TenantContext.requireOrganizationId();
        UUID userId = TenantContext.requireUserId();
        Resident resident = residentRepository.findByUserIdAndOrganizationId(userId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found"));

        List<Payment> payments = paymentRepository
                .findByOrganizationIdAndResidentIdOrderByPaymentDateDescCreatedAtDesc(orgId, resident.getId());
        return enrichPayments(orgId, payments);
    }

    @Transactional(readOnly = true)
    public ReceiptDownload downloadReceipt(UUID paymentId, AuthenticatedUser actor) {
        UUID orgId = TenantContext.requireOrganizationId();
        Payment payment = paymentRepository.findByIdAndOrganizationId(paymentId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if ("RESIDENT".equals(actor.role())) {
            Resident currentResident = residentRepository.findByUserIdAndOrganizationId(actor.userId(), orgId)
                    .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found"));
            if (!payment.getResidentId().equals(currentResident.getId())) {
                throw new AccessDeniedException("You cannot download receipts for another resident");
            }
        }

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        Resident resident = residentRepository.findByIdAndOrganizationId(payment.getResidentId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
        RentInvoice invoice = invoiceRepository.findByIdAndOrganizationId(payment.getRentInvoiceId(), orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Rent invoice not found"));

        byte[] pdfBytes = pdfReceiptService.generateReceipt(
                org.getName(),
                payment.getReceiptNumber(),
                resident.getFullName(),
                resident.getPhone(),
                invoice.getBillingMonth(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getReferenceNumber(),
                payment.getPaymentDate()
        );

        return new ReceiptDownload(payment.getReceiptNumber() + ".pdf", pdfBytes);
    }

    private List<PaymentResponse> enrichPayments(UUID orgId, List<Payment> payments) {
        if (payments.isEmpty()) {
            return List.of();
        }
        Map<UUID, Resident> residents = residentRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Resident::getId, Function.identity()));
        Map<UUID, RentInvoice> invoices = invoiceRepository
                .findByOrganizationIdOrderByBillingMonthDescCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(RentInvoice::getId, Function.identity()));

        return payments.stream().map(p -> {
            Resident res = residents.get(p.getResidentId());
            RentInvoice inv = invoices.get(p.getRentInvoiceId());
            return new PaymentResponse(
                    p.getId(),
                    p.getRentInvoiceId(),
                    p.getResidentId(),
                    res != null ? res.getFullName() : "Resident",
                    inv != null ? inv.getBillingMonth() : "-",
                    p.getAmount(),
                    p.getPaymentMethod(),
                    p.getReferenceNumber(),
                    p.getReceiptNumber(),
                    p.getPaymentDate(),
                    p.getNotes()
            );
        }).toList();
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record ReceiptDownload(String filename, byte[] content) {
    }
}
