package com.communityhero.controller;

import com.communityhero.dto.DashboardMetrics;
import com.communityhero.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the civic impact dashboard.
 * Returns aggregated metrics, trends, and activity feed.
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Get all dashboard metrics in a single response.
     * Includes: total counts, category breakdowns, monthly trends, activity feed.
     */
    @GetMapping("/metrics")
    public ResponseEntity<DashboardMetrics> getMetrics() {
        return ResponseEntity.ok(dashboardService.getMetrics());
    }
}
