package com.autofleet.autofleetcloud.dashboard.service;

import com.autofleet.autofleetcloud.alert.dto.AlertResponse;
import com.autofleet.autofleetcloud.alert.mapper.AlertMapper;
import com.autofleet.autofleetcloud.alert.repository.AlertRepository;
import com.autofleet.autofleetcloud.dashboard.dto.*;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.AlertStatus;
import com.autofleet.autofleetcloud.enums.VehicleStatus;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryResponse;
import com.autofleet.autofleetcloud.telemetry.mapper.TelemetryMapper;
import com.autofleet.autofleetcloud.telemetry.repository.TelemetryRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final VehicleRepository vehicleRepository;
    private final TelemetryRepository telemetryRepository;
    private final AlertRepository alertRepository;
    private final UserRepository userRepository;
    private final TelemetryMapper telemetryMapper;
    private final AlertMapper alertMapper;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    // ---------- Fleet Overview (ADMIN only or for all vehicles if user is ADMIN) ----------
    public FleetOverviewResponse getFleetOverview() {
        log.info("Generating fleet overview");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();
        // For simplicity: if user is ADMIN, we could fetch all vehicles – but we'll restrict to user's vehicles.
        long totalVehicles = vehicleRepository.countByOwnerId(userId);
        long online = vehicleRepository.countByOwnerIdAndStatus(userId, VehicleStatus.ONLINE);
        long offline = vehicleRepository.countByOwnerIdAndStatus(userId, VehicleStatus.OFFLINE);
        long activeAlerts = alertRepository.countActiveAlertsForUser(userId);
        long criticalAlerts = alertRepository.countByOwnerIdAndSeverityAndStatus(userId, AlertSeverity.CRITICAL, AlertStatus.ACTIVE);
        long telemetryCount = telemetryRepository.countByOwnerId(userId);

        return FleetOverviewResponse.builder()
                .totalVehicles(totalVehicles)
                .onlineVehicles(online)
                .offlineVehicles(offline)
                .activeAlerts(activeAlerts)
                .criticalAlerts(criticalAlerts)
                .telemetryRecords(telemetryCount)
                .build();
    }

    // ---------- Telemetry Statistics (aggregate) ----------
    public TelemetryStatisticsResponse getTelemetryStatistics() {
        log.info("Calculating telemetry statistics");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();
        return TelemetryStatisticsResponse.builder()
                .averageSpeed(telemetryRepository.averageSpeedForUser(userId))
                .averageFuel(telemetryRepository.averageFuelForUser(userId))
                .averageBattery(telemetryRepository.averageBatteryForUser(userId))
                .averageEngineTemperature(telemetryRepository.averageEngineTemperatureForUser(userId))
                .averageRpm(telemetryRepository.averageRpmForUser(userId))
                .build();
    }

    // ---------- Alert Statistics ----------
    public AlertStatisticsResponse getAlertStatistics() {
        log.info("Calculating alert statistics");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();
        return AlertStatisticsResponse.builder()
                .critical(alertRepository.countByOwnerIdAndSeverityAndStatus(userId, AlertSeverity.CRITICAL, AlertStatus.ACTIVE))
                .high(alertRepository.countByOwnerIdAndSeverityAndStatus(userId, AlertSeverity.HIGH, AlertStatus.ACTIVE))
                .medium(alertRepository.countByOwnerIdAndSeverityAndStatus(userId, AlertSeverity.MEDIUM, AlertStatus.ACTIVE))
                .low(alertRepository.countByOwnerIdAndSeverityAndStatus(userId, AlertSeverity.LOW, AlertStatus.ACTIVE))
                .resolved(alertRepository.countByOwnerIdAndStatus(userId, AlertStatus.RESOLVED))
                .build();
    }

    // ---------- Vehicle Dashboard ----------
    public VehicleDashboardResponse getVehicleDashboard(String vehicleId) {
        log.info("Generating dashboard for vehicle: {}", vehicleId);
        User currentUser = getCurrentUser();
        Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vehicleId));
        if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't own this vehicle");
        }

        // Latest telemetry
        var latestTelemetry = telemetryRepository.findTopByVehicleOrderByTimestampDesc(vehicle)
                .map(t -> LatestTelemetryForVehicleDto.builder()
                        .speed(t.getSpeed())
                        .engineTemperature(t.getEngineTemperature())
                        .batteryPercentage(t.getBatteryPercentage())
                        .fuelPercentage(t.getFuelPercentage())
                        .rpm(t.getRpm())
                        .latitude(t.getLatitude())
                        .longitude(t.getLongitude())
                        .odometer(t.getOdometer())
                        .timestamp(t.getTimestamp())
                        .build())
                .orElse(null);

        // Active alerts for this vehicle
        List<AlertResponse> activeAlerts = alertRepository.findAllByVehicleAndStatus(vehicle, AlertStatus.ACTIVE, Pageable.unpaged())
                .map(alertMapper::toResponse)
                .getContent();

        // Statistics for this vehicle (optional)
        Long vehicleIdLong = vehicle.getId();
        TelemetryStatisticsResponse stats = TelemetryStatisticsResponse.builder()
                .averageSpeed(telemetryRepository.averageSpeedForVehicle(vehicleIdLong))
                .averageFuel(telemetryRepository.averageFuelForVehicle(vehicleIdLong))
                .averageBattery(telemetryRepository.averageBatteryForVehicle(vehicleIdLong))
                .averageEngineTemperature(telemetryRepository.averageEngineTemperatureForVehicle(vehicleIdLong))
                .averageRpm(telemetryRepository.averageRpmForVehicle(vehicleIdLong))
                .build();

        return VehicleDashboardResponse.builder()
                .vehicleId(vehicle.getVehicleId())
                .status(vehicle.getStatus())
                .latestTelemetry(latestTelemetry)
                .activeAlerts(activeAlerts)
                .statistics(stats)
                .build();
    }

    // ---------- Recent Activity ----------
    public RecentActivityResponse getRecentActivity(int limit) {
        log.info("Fetching recent activity");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();
        Pageable pageable = PageRequest.of(0, limit);

        List<TelemetryResponse> recentTelemetry = telemetryRepository.findRecentTelemetryByOwnerId(userId, pageable)
                .map(telemetryMapper::toResponse)
                .getContent();

        List<AlertResponse> recentAlerts = alertRepository.findRecentAlertsByOwnerId(userId, pageable)
                .map(alertMapper::toResponse)
                .getContent();

        return RecentActivityResponse.builder()
                .recentTelemetry(recentTelemetry)
                .recentAlerts(recentAlerts)
                .build();
    }
}