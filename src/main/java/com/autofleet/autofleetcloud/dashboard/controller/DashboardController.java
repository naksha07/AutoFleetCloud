package com.autofleet.autofleetcloud.dashboard.controller;

import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.dashboard.dto.*;
import com.autofleet.autofleetcloud.dtc.dto.DtcStatsResponse;
import com.autofleet.autofleetcloud.notification.dto.NotificationStatsResponse;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceStatsResponse;
import com.autofleet.autofleetcloud.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Dashboard", description = "Fleet analytics and dashboard APIs")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Fleet overview")
    @GetMapping("/overview")
    public ResponseEntity<ApiResult<FleetOverviewResponse>> getFleetOverview() {
        log.info("📥 Dashboard overview endpoint called");
        FleetOverviewResponse data = dashboardService.getFleetOverview();
        return ResponseEntity.ok(ApiResult.success("Fleet overview retrieved", data));
    }

    @Operation(summary = "Telemetry statistics")
    @GetMapping("/telemetry-stats")
    public ResponseEntity<ApiResult<TelemetryStatisticsResponse>> getTelemetryStatistics() {
        log.info("📥 Telemetry statistics endpoint called");
        return ResponseEntity.ok(ApiResult.success("Telemetry stats retrieved", dashboardService.getTelemetryStatistics()));
    }

    @Operation(summary = "Alert statistics")
    @GetMapping("/alert-stats")
    public ResponseEntity<ApiResult<AlertStatisticsResponse>> getAlertStatistics() {
        log.info("📥 Alert statistics endpoint called");
        return ResponseEntity.ok(ApiResult.success("Alert stats retrieved", dashboardService.getAlertStatistics()));
    }

    @Operation(summary = "Vehicle dashboard (includes DTCs)")
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResult<VehicleDashboardResponse>> getVehicleDashboard(@PathVariable String vehicleId) {
        log.info("📥 Vehicle dashboard endpoint called for vehicle: {}", vehicleId);
        VehicleDashboardResponse data = dashboardService.getVehicleDashboard(vehicleId);
        return ResponseEntity.ok(ApiResult.success("Vehicle dashboard retrieved", data));
    }

    @Operation(summary = "Recent activity")
    @GetMapping("/recent")
    public ResponseEntity<ApiResult<RecentActivityResponse>> getRecentActivity(
            @RequestParam(defaultValue = "10") int limit) {
        log.info("📥 Recent activity endpoint called");
        return ResponseEntity.ok(ApiResult.success("Recent activity retrieved", dashboardService.getRecentActivity(limit)));
    }

    @Operation(summary = "DTC statistics")
    @GetMapping("/dtc-stats")
    public ResponseEntity<ApiResult<DtcStatsResponse>> getDtcStats() {
        log.info("📥 DTC statistics endpoint called");
        return ResponseEntity.ok(ApiResult.success("DTC stats retrieved", dashboardService.getDtcStats()));
    }

    @Operation(summary = "Notification statistics")
    @GetMapping("/notification-stats")
    public ResponseEntity<ApiResult<NotificationStatsResponse>> getNotificationStats() {
        log.info("📥 Notification statistics endpoint called");
        return ResponseEntity.ok(ApiResult.success("Notification stats retrieved", dashboardService.getNotificationStats()));
    }

    @Operation(summary = "Maintenance statistics")
    @GetMapping("/maintenance-stats")
    public ResponseEntity<ApiResult<MaintenanceStatsResponse>> getMaintenanceStats() {
        log.info("📥 Maintenance statistics endpoint called");
        return ResponseEntity.ok(ApiResult.success("Maintenance stats retrieved", dashboardService.getMaintenanceStats()));
    }

    // ===== TEST: Cache test endpoint =====
    @GetMapping("/test-cache")
    public ResponseEntity<String> testCache() {
        log.info("📥 Test cache endpoint called");
        return ResponseEntity.ok(dashboardService.testCache());
    }
}