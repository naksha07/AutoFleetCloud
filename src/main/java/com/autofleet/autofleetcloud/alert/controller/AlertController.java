package com.autofleet.autofleetcloud.alert.controller;

import com.autofleet.autofleetcloud.alert.dto.AlertResponse;
import com.autofleet.autofleetcloud.alert.dto.AlertResolveRequest;
import com.autofleet.autofleetcloud.alert.service.AlertService;
import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.enums.AlertStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Alerts", description = "APIs for managing vehicle alerts")
public class AlertController {

    private final AlertService alertService;

    @Operation(summary = "Get all alerts for a vehicle")
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResult<Page<AlertResponse>>> getAlertsForVehicle(
            @PathVariable String vehicleId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching alerts for vehicle: {}", vehicleId);
        Page<AlertResponse> alerts = alertService.getAlertsForVehicle(vehicleId, pageable);
        return ResponseEntity.ok(ApiResult.success("Alerts retrieved", alerts));
    }

    @Operation(summary = "Get active alerts for a vehicle")
    @GetMapping("/vehicle/{vehicleId}/active")
    public ResponseEntity<ApiResult<Page<AlertResponse>>> getActiveAlertsForVehicle(
            @PathVariable String vehicleId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching active alerts for vehicle: {}", vehicleId);
        Page<AlertResponse> alerts = alertService.getAlertsForVehicleByStatus(vehicleId, AlertStatus.ACTIVE, pageable);
        return ResponseEntity.ok(ApiResult.success("Active alerts retrieved", alerts));
    }

    @Operation(summary = "Get all alerts (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResult<Page<AlertResponse>>> getAllAlerts(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching all alerts (admin)");
        Page<AlertResponse> alerts = alertService.getAllAlerts(pageable);
        return ResponseEntity.ok(ApiResult.success("All alerts retrieved", alerts));
    }

    @Operation(summary = "Get active alerts (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/active")
    public ResponseEntity<ApiResult<Page<AlertResponse>>> getActiveAlerts(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching all active alerts (admin)");
        Page<AlertResponse> alerts = alertService.getActiveAlerts(pageable);
        return ResponseEntity.ok(ApiResult.success("Active alerts retrieved", alerts));
    }

    @Operation(summary = "Resolve an alert")
    @PatchMapping("/{alertId}/resolve")
    public ResponseEntity<ApiResult<AlertResponse>> resolveAlert(
            @PathVariable Long alertId,
            @RequestBody(required = false) AlertResolveRequest request) {
        log.info("Resolving alert with id: {}", alertId);
        AlertResponse resolved = alertService.resolveAlert(alertId);
        return ResponseEntity.ok(ApiResult.success("Alert resolved", resolved));
    }

    @Operation(summary = "Get count of active alerts (for dashboard)")
    @GetMapping("/count/active")
    public ResponseEntity<ApiResult<Long>> countActiveAlerts() {
        long count = alertService.countActiveAlerts();
        return ResponseEntity.ok(ApiResult.success("Active alerts count", count));
    }

    @Operation(summary = "Get count of active alerts for a vehicle (for dashboard)")
    @GetMapping("/vehicle/{vehicleId}/count/active")
    public ResponseEntity<ApiResult<Long>> countActiveAlertsForVehicle(@PathVariable String vehicleId) {
        long count = alertService.countActiveAlertsForVehicle(vehicleId);
        return ResponseEntity.ok(ApiResult.success("Active alerts count for vehicle", count));
    }
}