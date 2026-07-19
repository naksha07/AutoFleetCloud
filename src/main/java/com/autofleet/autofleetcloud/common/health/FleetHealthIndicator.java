package com.autofleet.autofleetcloud.common.health;

import com.autofleet.autofleetcloud.alert.repository.AlertRepository;
import com.autofleet.autofleetcloud.dtc.repository.DtcRepository;
import com.autofleet.autofleetcloud.enums.AlertStatus;
import com.autofleet.autofleetcloud.enums.DtcStatus;
import com.autofleet.autofleetcloud.enums.MaintenanceStatus;
import com.autofleet.autofleetcloud.enums.NotificationStatus;
import com.autofleet.autofleetcloud.enums.VehicleStatus;
import com.autofleet.autofleetcloud.maintenance.repository.MaintenanceRepository;
import com.autofleet.autofleetcloud.notification.repository.NotificationRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class FleetHealthIndicator implements HealthIndicator {

    private final VehicleRepository vehicleRepository;
    private final AlertRepository alertRepository;
    private final DtcRepository dtcRepository;
    private final NotificationRepository notificationRepository;
    private final MaintenanceRepository maintenanceRepository;

    @Override
    public Health health() {
        // Get global counts (for all vehicles, not per user)
        long totalVehicles = vehicleRepository.count();
        long onlineVehicles = vehicleRepository.countAllByStatus(VehicleStatus.ONLINE);
        long offlineVehicles = vehicleRepository.countAllByStatus(VehicleStatus.OFFLINE);

        long activeAlerts = alertRepository.countByStatus(AlertStatus.ACTIVE);
        long activeDtcs = dtcRepository.countByStatus(DtcStatus.OPEN);

        long unreadNotifications = notificationRepository.countByStatus(NotificationStatus.UNREAD);
        long pendingMaintenance = maintenanceRepository.countByStatus(MaintenanceStatus.PENDING);

        // Build detailed health response
        Map<String, Object> details = new HashMap<>();
        details.put("vehiclesOnline", onlineVehicles);
        details.put("vehiclesOffline", offlineVehicles);
        details.put("totalVehicles", totalVehicles);
        details.put("activeAlerts", activeAlerts);
        details.put("activeDTCs", activeDtcs);
        details.put("pendingMaintenance", pendingMaintenance);
        details.put("unreadNotifications", unreadNotifications);

        // Overall health is UP if the app is running (always UP unless critical failure)
        return Health.up()
                .withDetails(details)
                .build();
    }
}