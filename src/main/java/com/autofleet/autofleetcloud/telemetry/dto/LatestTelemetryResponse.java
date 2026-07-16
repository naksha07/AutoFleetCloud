package com.autofleet.autofleetcloud.telemetry.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LatestTelemetryResponse {
    private String vehicleId;
    private Double speed;
    private Double fuelPercentage;
    private Double batteryPercentage;
    private LocalDateTime timestamp;
}