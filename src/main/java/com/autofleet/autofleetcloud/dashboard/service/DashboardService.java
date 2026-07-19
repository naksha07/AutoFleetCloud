package com.autofleet.autofleetcloud.dashboard.service;

import com.autofleet.autofleetcloud.alert.dto.AlertResponse;
import com.autofleet.autofleetcloud.alert.mapper.AlertMapper;
import com.autofleet.autofleetcloud.alert.repository.AlertRepository;
import com.autofleet.autofleetcloud.dashboard.dto.*;
import com.autofleet.autofleetcloud.dtc.dto.DtcResponse;
import com.autofleet.autofleetcloud.dtc.dto.DtcStatsResponse;
import com.autofleet.autofleetcloud.dtc.mapper.DtcMapper;
import com.autofleet.autofleetcloud.dtc.repository.DtcRepository;
import com.autofleet.autofleetcloud.dtc.service.DtcService;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.*;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceStatsResponse;
import com.autofleet.autofleetcloud.maintenance.service.MaintenanceService;
import com.autofleet.autofleetcloud.notification.dto.NotificationStatsResponse;
import com.autofleet.autofleetcloud.notification.service.NotificationService;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryResponse;
import com.autofleet.autofleetcloud.telemetry.mapper.TelemetryMapper;
import com.autofleet.autofleetcloud.telemetry.repository.TelemetryRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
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

    // ===== Repositories =====
    private final VehicleRepository vehicleRepository;
    private final TelemetryRepository telemetryRepository;
    private final AlertRepository alertRepository;
    private final DtcRepository dtcRepository;
    private final UserRepository userRepository;

    // ===== Mappers =====
    private final TelemetryMapper telemetryMapper;
    private final AlertMapper alertMapper;
    private final DtcMapper dtcMapper;

    // ===== Services =====
    private final DtcService dtcService;
    private final NotificationService notificationService;
    private final MaintenanceService maintenanceService;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    // ===== FLEET OVERVIEW (CACHED) =====
    @Cacheable(value = "fleetOverview", key = "#root.methodName")
    public FleetOverviewResponse getFleetOverview() {
        log.info("📊 Executing getFleetOverview() – method called (cache miss)");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();

        long totalVehicles = vehicleRepository.countByOwnerId(userId);
        long online = vehicleRepository.countByOwnerIdAndStatus(userId, VehicleStatus.ONLINE);
        long offline = vehicleRepository.countByOwnerIdAndStatus(userId, VehicleStatus.OFFLINE);
        long activeAlerts = alertRepository.countActiveAlertsForUser(userId);
        long criticalAlerts = alertRepository.countByOwnerIdAndSeverityAndStatus(
                userId, AlertSeverity.CRITICAL, AlertStatus.ACTIVE);
        long telemetryCount = telemetryRepository.countByOwnerId(userId);
        long unreadNotifications = notificationService.countUnreadForUser(userId);
        long pendingMaintenance = maintenanceService.countPendingForUser(userId);

        return FleetOverviewResponse.builder()
                .totalVehicles(totalVehicles)
                .onlineVehicles(online)
                .offlineVehicles(offline)
                .activeAlerts(activeAlerts)
                .criticalAlerts(criticalAlerts)
                .telemetryRecords(telemetryCount)
                .unreadNotifications(unreadNotifications)
                .pendingMaintenance(pendingMaintenance)
                .build();
    }

    // ===== TELEMETRY STATISTICS (CACHED) =====
    @Cacheable(value = "telemetryStats", key = "#root.methodName")
    public TelemetryStatisticsResponse getTelemetryStatistics() {
        log.info("📊 Executing getTelemetryStatistics() – method called (cache miss)");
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

    // ===== ALERT STATISTICS (CACHED) =====
    @Cacheable(value = "alertStats", key = "#root.methodName")
    public AlertStatisticsResponse getAlertStatistics() {
        log.info("📊 Executing getAlertStatistics() – method called (cache miss)");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();

        return AlertStatisticsResponse.builder()
                .critical(alertRepository.countByOwnerIdAndSeverityAndStatus(
                        userId, AlertSeverity.CRITICAL, AlertStatus.ACTIVE))
                .high(alertRepository.countByOwnerIdAndSeverityAndStatus(
                        userId, AlertSeverity.HIGH, AlertStatus.ACTIVE))
                .medium(alertRepository.countByOwnerIdAndSeverityAndStatus(
                        userId, AlertSeverity.MEDIUM, AlertStatus.ACTIVE))
                .low(alertRepository.countByOwnerIdAndSeverityAndStatus(
                        userId, AlertSeverity.LOW, AlertStatus.ACTIVE))
                .resolved(alertRepository.countByOwnerIdAndStatus(
                        userId, AlertStatus.RESOLVED))
                .build();
    }

    // ===== VEHICLE DASHBOARD (CACHED PER VEHICLE) =====
    @Cacheable(value = "vehicleDashboard", key = "#vehicleId")
    public VehicleDashboardResponse getVehicleDashboard(String vehicleId) {
        log.info("🚗 Executing getVehicleDashboard({}) – method called (cache miss)", vehicleId);

        User currentUser = getCurrentUser();
        Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vehicleId));

        if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't own this vehicle");
        }

        Long vehiclePk = vehicle.getId();

        // ---- Latest telemetry ----
        LatestTelemetryForVehicleDto latestTelemetry = telemetryRepository
                .findTopByVehicleOrderByTimestampDesc(vehicle)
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

        // ---- Active Alerts ----
        List<AlertResponse> activeAlerts = alertRepository
                .findAllByVehicleAndStatus(vehicle, AlertStatus.ACTIVE, Pageable.unpaged())
                .map(alertMapper::toResponse)
                .getContent();

        // ---- Active DTCs ----
        List<DtcResponse> activeDtcs = dtcRepository
                .findAllByVehicleAndStatus(vehicle, DtcStatus.OPEN)
                .stream()
                .map(dtcMapper::toResponse)
                .collect(Collectors.toList());

        // ---- Statistics ----
        TelemetryStatisticsResponse stats = TelemetryStatisticsResponse.builder()
                .averageSpeed(telemetryRepository.averageSpeedForVehicle(vehiclePk))
                .averageFuel(telemetryRepository.averageFuelForVehicle(vehiclePk))
                .averageBattery(telemetryRepository.averageBatteryForVehicle(vehiclePk))
                .averageEngineTemperature(telemetryRepository.averageEngineTemperatureForVehicle(vehiclePk))
                .averageRpm(telemetryRepository.averageRpmForVehicle(vehiclePk))
                .build();

        return VehicleDashboardResponse.builder()
                .vehicleId(vehicle.getVehicleId())
                .status(vehicle.getStatus())
                .latestTelemetry(latestTelemetry)
                .activeAlerts(activeAlerts)
                .dtcs(activeDtcs)
                .statistics(stats)
                .build();
    }

    // ===== RECENT ACTIVITY (NOT CACHED – ALWAYS FRESH) =====
    public RecentActivityResponse getRecentActivity(int limit) {
        log.info("📋 Executing getRecentActivity() – not cached");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();
        Pageable pageable = PageRequest.of(0, limit);

        List<TelemetryResponse> recentTelemetry = telemetryRepository
                .findRecentTelemetryByOwnerId(userId, pageable)
                .map(telemetryMapper::toResponse)
                .getContent();

        List<AlertResponse> recentAlerts = alertRepository
                .findRecentAlertsByOwnerId(userId, pageable)
                .map(alertMapper::toResponse)
                .getContent();

        return RecentActivityResponse.builder()
                .recentTelemetry(recentTelemetry)
                .recentAlerts(recentAlerts)
                .build();
    }

    // ===== DTC STATISTICS (CACHED) =====
    @Cacheable(value = "dtcStats", key = "#root.methodName")
    public DtcStatsResponse getDtcStats() {
        log.info("📊 Executing getDtcStats() – method called (cache miss)");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();

        long active = dtcService.countActiveDtcsForUser(userId);
        long resolved = dtcService.countByOwnerIdAndStatus(userId, DtcStatus.RESOLVED);

        long critical = dtcService.countByOwnerIdAndSeverityAndStatus(
                userId, AlertSeverity.CRITICAL, DtcStatus.OPEN);
        long high = dtcService.countByOwnerIdAndSeverityAndStatus(
                userId, AlertSeverity.HIGH, DtcStatus.OPEN);
        long medium = dtcService.countByOwnerIdAndSeverityAndStatus(
                userId, AlertSeverity.MEDIUM, DtcStatus.OPEN);
        long low = dtcService.countByOwnerIdAndSeverityAndStatus(
                userId, AlertSeverity.LOW, DtcStatus.OPEN);

        long total = active + resolved;
        return DtcStatsResponse.builder()
                .active(active)
                .resolved(resolved)
                .critical(critical)
                .high(high)
                .medium(medium)
                .low(low)
                .total(total)
                .build();
    }

    // ===== NOTIFICATION STATISTICS (CACHED) =====
    @Cacheable(value = "notificationStats", key = "#root.methodName")
    public NotificationStatsResponse getNotificationStats() {
        log.info("📊 Executing getNotificationStats() – method called (cache miss)");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();

        long unread = notificationService.countUnreadForUser(userId);
        long read = notificationService.countByOwnerIdAndPriorityAndStatus(userId, null, NotificationStatus.READ);

        long critical = notificationService.countByOwnerIdAndPriorityAndStatus(
                userId, NotificationPriority.CRITICAL, NotificationStatus.UNREAD);
        long high = notificationService.countByOwnerIdAndPriorityAndStatus(
                userId, NotificationPriority.HIGH, NotificationStatus.UNREAD);
        long medium = notificationService.countByOwnerIdAndPriorityAndStatus(
                userId, NotificationPriority.MEDIUM, NotificationStatus.UNREAD);
        long low = notificationService.countByOwnerIdAndPriorityAndStatus(
                userId, NotificationPriority.LOW, NotificationStatus.UNREAD);

        long total = unread + read;
        return NotificationStatsResponse.builder()
                .unread(unread)
                .read(read)
                .critical(critical)
                .high(high)
                .medium(medium)
                .low(low)
                .total(total)
                .build();
    }

    // ===== MAINTENANCE STATISTICS (CACHED) =====
    @Cacheable(value = "maintenanceStats", key = "#root.methodName")
    public MaintenanceStatsResponse getMaintenanceStats() {
        log.info("📊 Executing getMaintenanceStats() – method called (cache miss)");
        User currentUser = getCurrentUser();
        Long userId = currentUser.getId();

        long pending = maintenanceService.countPendingForUser(userId);
        long completed = maintenanceService.countCompletedForUser(userId);
        long overdue = maintenanceService.countOverdueForUser(userId);
        long total = pending + completed;

        return MaintenanceStatsResponse.builder()
                .pending(pending)
                .completed(completed)
                .overdue(overdue)
                .total(total)
                .build();
    }

    // ===== TEST CACHE METHOD (FOR DEBUGGING) =====
    @Cacheable("testCache")
    public String testCache() {
        log.info("🔥 testCache called – should be cached");
        return "Hello from cache!";
    }
}