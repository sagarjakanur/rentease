package com.rentease.payment;

import com.rentease.common.api.ApiResponse;
import com.rentease.payment.dto.PaymentResponse;
import com.rentease.payment.dto.RecordPaymentRequest;
import com.rentease.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Payment verification and PDF receipt download endpoints.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<List<PaymentResponse>> list() {
        return ApiResponse.ok(paymentService.listPayments());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('RESIDENT')")
    public ApiResponse<List<PaymentResponse>> myPayments() {
        return ApiResponse.ok(paymentService.listMyPayments());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> record(@Valid @RequestBody RecordPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Payment verified and recorded", paymentService.recordPayment(request)));
    }

    @GetMapping("/{paymentId}/receipt")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'RESIDENT')")
    public ResponseEntity<byte[]> downloadReceipt(
            @PathVariable UUID paymentId,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        PaymentService.ReceiptDownload receipt = paymentService.downloadReceipt(paymentId, principal);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(receipt.filename()).build());
        return new ResponseEntity<>(receipt.content(), headers, HttpStatus.OK);
    }
}
