package com.autofleet.autofleetcloud.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TelemetryStatisticsResponse {
    private Double averageSpeed;
    private Double averageFuel;
    private Double averageBattery;
    private Double averageEngineTemperature;
    private Double averageRpm;
}