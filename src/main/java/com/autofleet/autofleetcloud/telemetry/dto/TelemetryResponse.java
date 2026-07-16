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
public class TelemetryResponse {
    private Long id;
    private String vehicleId;
    private Double speed;
    private Double engineTemperature;
    private Double batteryPercentage;
    private Double fuelPercentage;
    private Integer rpm;
    private Double latitude;
    private Double longitude;
    private Double odometer;
    private LocalDateTime timestamp;
}