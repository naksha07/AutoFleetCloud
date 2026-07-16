package com.autofleet.autofleetcloud.telemetry.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TelemetryRequest {

    @NotBlank(message = "Vehicle ID is required")
    private String vehicleId;

    @NotNull(message = "Speed is required")
    @Min(value = 0, message = "Speed must be at least 0")
    @Max(value = 350, message = "Speed cannot exceed 350 km/h")
    private Double speed;

    @NotNull(message = "Engine temperature is required")
    @Min(value = -40, message = "Engine temperature cannot be below -40°C")
    @Max(value = 180, message = "Engine temperature cannot exceed 180°C")
    private Double engineTemperature;

    @NotNull(message = "Battery percentage is required")
    @Min(value = 0, message = "Battery must be at least 0%")
    @Max(value = 100, message = "Battery cannot exceed 100%")
    private Double batteryPercentage;

    @NotNull(message = "Fuel percentage is required")
    @Min(value = 0, message = "Fuel must be at least 0%")
    @Max(value = 100, message = "Fuel cannot exceed 100%")
    private Double fuelPercentage;

    @NotNull(message = "RPM is required")
    @Min(value = 0, message = "RPM must be at least 0")
    @Max(value = 10000, message = "RPM cannot exceed 10000")
    private Integer rpm;

    @NotNull(message = "Latitude is required")
    @Min(value = -90, message = "Latitude must be between -90 and 90")
    @Max(value = 90, message = "Latitude must be between -90 and 90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @Min(value = -180, message = "Longitude must be between -180 and 180")
    @Max(value = 180, message = "Longitude must be between -180 and 180")
    private Double longitude;

    @NotNull(message = "Odometer is required")
    @Min(value = 0, message = "Odometer cannot be negative")
    private Double odometer;
}