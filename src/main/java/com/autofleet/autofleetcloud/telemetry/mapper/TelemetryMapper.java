package com.autofleet.autofleetcloud.telemetry.mapper;

import com.autofleet.autofleetcloud.entity.Telemetry;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.telemetry.dto.LatestTelemetryResponse;
import com.autofleet.autofleetcloud.telemetry.dto.LocationResponse;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryRequest;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TelemetryMapper {

    public Telemetry toEntity(TelemetryRequest request, Vehicle vehicle) {
        return Telemetry.builder()
                .speed(request.getSpeed())
                .engineTemperature(request.getEngineTemperature())
                .batteryPercentage(request.getBatteryPercentage())
                .fuelPercentage(request.getFuelPercentage())
                .rpm(request.getRpm())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .odometer(request.getOdometer())
                .timestamp(LocalDateTime.now())
                .vehicle(vehicle)
                .build();
    }

    public TelemetryResponse toResponse(Telemetry telemetry) {
        return TelemetryResponse.builder()
                .id(telemetry.getId())
                .vehicleId(telemetry.getVehicle().getVehicleId())
                .speed(telemetry.getSpeed())
                .engineTemperature(telemetry.getEngineTemperature())
                .batteryPercentage(telemetry.getBatteryPercentage())
                .fuelPercentage(telemetry.getFuelPercentage())
                .rpm(telemetry.getRpm())
                .latitude(telemetry.getLatitude())
                .longitude(telemetry.getLongitude())
                .odometer(telemetry.getOdometer())
                .timestamp(telemetry.getTimestamp())
                .build();
    }

    public LatestTelemetryResponse toLatestResponse(Telemetry telemetry) {
        return LatestTelemetryResponse.builder()
                .vehicleId(telemetry.getVehicle().getVehicleId())
                .speed(telemetry.getSpeed())
                .fuelPercentage(telemetry.getFuelPercentage())
                .batteryPercentage(telemetry.getBatteryPercentage())
                .timestamp(telemetry.getTimestamp())
                .build();
    }

    public LocationResponse toLocationResponse(Telemetry telemetry) {
        return LocationResponse.builder()
                .vehicleId(telemetry.getVehicle().getVehicleId())
                .latitude(telemetry.getLatitude())
                .longitude(telemetry.getLongitude())
                .timestamp(telemetry.getTimestamp())
                .build();
    }
}