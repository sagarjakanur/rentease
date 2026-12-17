package com.rentease.dashboard;

import com.rentease.common.api.ApiResponse;
import com.rentease.dashboard.dto.DashboardSummaryResponse;
import com.rentease.dashboard.dto.ReportsResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dashboard KPI and financial reporting endpoints.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ApiResponse<DashboardSummaryResponse> summary() {
        return ApiResponse.ok(dashboardService.getSummary());
    }

    @GetMapping("/reports")
    @PreAuthorize("hasRole('OWNER')")
    public ApiResponse<ReportsResponse> reports() {
        return ApiResponse.ok(dashboardService.getReports());
    }
}
