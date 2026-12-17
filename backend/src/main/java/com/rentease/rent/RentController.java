package com.rentease.rent;

import com.rentease.common.api.ApiResponse;
import com.rentease.rent.dto.GenerateRentInvoicesRequest;
import com.rentease.rent.dto.GenerateRentInvoicesResult;
import com.rentease.rent.dto.RentInvoiceResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Monthly rent invoice generation and listing endpoints.
 */
@RestController
@RequestMapping("/api/rent")
public class RentController {

    private final RentService rentService;

    public RentController(RentService rentService) {
        this.rentService = rentService;
    }

    @GetMapping("/invoices")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<List<RentInvoiceResponse>> listInvoices(
            @RequestParam(required = false) String billingMonth
    ) {
        return ApiResponse.ok(rentService.listInvoices(billingMonth));
    }

    @PostMapping("/invoices/generate")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<GenerateRentInvoicesResult> generate(
            @Valid @RequestBody GenerateRentInvoicesRequest request
    ) {
        return ApiResponse.ok("Rent invoices processed", rentService.generateMonthlyInvoices(request));
    }

    @GetMapping("/my-invoices")
    @PreAuthorize("hasRole('RESIDENT')")
    public ApiResponse<List<RentInvoiceResponse>> myInvoices() {
        return ApiResponse.ok(rentService.listMyInvoices());
    }
}
