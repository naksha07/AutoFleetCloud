package com.autofleet.autofleetcloud.maintenance.controller;

import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceScheduleRequest;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceScheduleResponse;
import com.autofleet.autofleetcloud.maintenance.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Maintenance", description = "Vehicle maintenance scheduling")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @Operation(summary = "Create a maintenance schedule")
    @PostMapping("/schedule")
    public ResponseEntity<ApiResult<MaintenanceScheduleResponse>> createSchedule(
            @Valid @RequestBody MaintenanceScheduleRequest request) {
        log.info("Creating maintenance schedule for vehicle: {}", request.getVehicleId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResult.success("Maintenance schedule created",
                        maintenanceService.createSchedule(request)));
    }

    @Operation(summary = "Get all maintenance schedules (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResult<Page<MaintenanceScheduleResponse>>> getAllSchedules(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching all maintenance schedules (admin)");
        return ResponseEntity.ok(ApiResult.success("Schedules retrieved",
                maintenanceService.getAllSchedules(pageable)));
    }

    @Operation(summary = "Get maintenance schedules for a vehicle")
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResult<Page<MaintenanceScheduleResponse>>> getSchedulesForVehicle(
            @PathVariable String vehicleId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching maintenance schedules for vehicle: {}", vehicleId);
        return ResponseEntity.ok(ApiResult.success("Schedules retrieved",
                maintenanceService.getSchedulesForVehicle(vehicleId, pageable)));
    }

    @Operation(summary = "Complete a maintenance schedule")
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResult<MaintenanceScheduleResponse>> completeSchedule(@PathVariable Long id) {
        log.info("Completing maintenance schedule: {}", id);
        return ResponseEntity.ok(ApiResult.success("Maintenance completed",
                maintenanceService.completeSchedule(id)));
    }
}
