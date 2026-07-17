package com.autofleet.autofleetcloud.dashboard.dto;

import com.autofleet.autofleetcloud.alert.dto.AlertResponse;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivityResponse {
    private List<TelemetryResponse> recentTelemetry;
    private List<AlertResponse> recentAlerts;
    // later: recent DTCs
}