package com.autofleet.autofleetcloud.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FleetOverviewResponse {
    private long totalVehicles;
    private long onlineVehicles;
    private long offlineVehicles;
    private long activeAlerts;
    private long criticalAlerts;
    private long telemetryRecords;
    private long unreadNotifications;
    private long pendingMaintenance;
}