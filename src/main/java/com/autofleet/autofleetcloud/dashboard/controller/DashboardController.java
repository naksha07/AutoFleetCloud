package com.autofleet.autofleetcloud.dashboard.controller;

import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.dashboard.dto.*;
import com.autofleet.autofleetcloud.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Dashboard", description = "Fleet analytics and dashboard APIs")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Fleet overview", description = "Aggregated fleet metrics for the authenticated user.")
    @GetMapping("/overview")
    public ResponseEntity<ApiResult<FleetOverviewResponse>> getFleetOverview() {
        log.info("Dashboard overview requested");
        FleetOverviewResponse data = dashboardService.getFleetOverview();
        return ResponseEntity.ok(ApiResult.success("Fleet overview retrieved", data));
    }

    @Operation(summary = "Telemetry statistics", description = "Average telemetry values across the user's fleet.")
    @GetMapping("/telemetry-stats")
    public ResponseEntity<ApiResult<TelemetryStatisticsResponse>> getTelemetryStatistics() {
        log.info("Telemetry statistics requested");
        TelemetryStatisticsResponse data = dashboardService.getTelemetryStatistics();
        return ResponseEntity.ok(ApiResult.success("Telemetry statistics retrieved", data));
    }

    @Operation(summary = "Alert statistics", description = "Counts of alerts by severity and status.")
    @GetMapping("/alert-stats")
    public ResponseEntity<ApiResult<AlertStatisticsResponse>> getAlertStatistics() {
        log.info("Alert statistics requested");
        AlertStatisticsResponse data = dashboardService.getAlertStatistics();
        return ResponseEntity.ok(ApiResult.success("Alert statistics retrieved", data));
    }

    @Operation(summary = "Vehicle dashboard", description = "Detailed dashboard for a specific vehicle.")
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResult<VehicleDashboardResponse>> getVehicleDashboard(@PathVariable String vehicleId) {
        log.info("Vehicle dashboard requested for vehicle: {}", vehicleId);
        VehicleDashboardResponse data = dashboardService.getVehicleDashboard(vehicleId);
        return ResponseEntity.ok(ApiResult.success("Vehicle dashboard retrieved", data));
    }

    @Operation(summary = "Recent activity", description = "Most recent telemetry and alerts for the user's fleet.")
    @GetMapping("/recent")
    public ResponseEntity<ApiResult<RecentActivityResponse>> getRecentActivity(
            @RequestParam(defaultValue = "10") int limit) {
        log.info("Recent activity requested (limit: {})", limit);
        RecentActivityResponse data = dashboardService.getRecentActivity(limit);
        return ResponseEntity.ok(ApiResult.success("Recent activity retrieved", data));
    }
}