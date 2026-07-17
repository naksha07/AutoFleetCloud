package com.autofleet.autofleetcloud.dashboard.dto;

import com.autofleet.autofleetcloud.alert.dto.AlertResponse;
import com.autofleet.autofleetcloud.dtc.dto.DtcResponse;
import com.autofleet.autofleetcloud.enums.VehicleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDashboardResponse {
    private String vehicleId;
    private VehicleStatus status;
    private LatestTelemetryForVehicleDto latestTelemetry;
    private List<AlertResponse> activeAlerts;
    private List<DtcResponse> dtcs;          // <-- FIX: added this field
    private TelemetryStatisticsResponse statistics;
}