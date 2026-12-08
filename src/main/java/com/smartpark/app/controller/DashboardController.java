package com.smartpark.app.controller;

import org.springframework.web.bind.annotation.*;

import com.smartpark.app.dto.*;
import com.smartpark.app.service.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final ReportService reportService;

    // Get dashboard details
    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {

        return dashboardService.getDashboard();
    }

    // Get booking and payment statistics
    @GetMapping("/statistics")
    public DashboardStatistics getStatistics() {

        return new DashboardStatistics(
                reportService.getBookingStatistics(),
                reportService.getPaymentStatistics()
        );
    }

    // Combined statistics response
    public record DashboardStatistics(
            BookingStatisticsResponse bookingStatistics,
            PaymentStatisticsResponse paymentStatistics
    ) {
    }
}