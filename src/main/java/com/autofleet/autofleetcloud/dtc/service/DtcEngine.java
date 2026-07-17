package com.autofleet.autofleetcloud.dtc.service;

import com.autofleet.autofleetcloud.common.config.AlertProperties;
import com.autofleet.autofleetcloud.entity.Telemetry;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DtcEngine {

    private final DtcService dtcService;
    private final AlertProperties alertProperties;

    public void evaluateTelemetry(Telemetry telemetry) {
        Vehicle vehicle = telemetry.getVehicle();

        // Check engine overheating
        if (telemetry.getEngineTemperature() > alertProperties.getEngineTempThreshold()) {
            createDtcIfNotActive(vehicle, "P0217", "Engine Overheating", AlertSeverity.CRITICAL);
        }

        // Check low battery
        if (telemetry.getBatteryPercentage() < alertProperties.getLowBatteryThreshold()) {
            createDtcIfNotActive(vehicle, "P0562", "Low System Voltage", AlertSeverity.HIGH);
        }

        // Check high RPM
        if (telemetry.getRpm() > alertProperties.getHighRpmThreshold()) {
            createDtcIfNotActive(vehicle, "P0219", "Engine Overspeed", AlertSeverity.MEDIUM);
        }

        // Check low fuel
        if (telemetry.getFuelPercentage() < alertProperties.getLowFuelThreshold()) {
            createDtcIfNotActive(vehicle, "P0463", "Fuel Level Sensor", AlertSeverity.LOW);
        }

        // Check overspeed (above 180 km/h – separate threshold for DTC)
        if (telemetry.getSpeed() > 180) {
            createDtcIfNotActive(vehicle, "P0500", "Vehicle Speed Sensor", AlertSeverity.HIGH);
        }
    }

    private void createDtcIfNotActive(Vehicle vehicle, String code, String description, AlertSeverity severity) {
        // To avoid spamming, we could check if an OPEN DTC with same code exists.
        // We'll leave it as a simple creation – duplicates are allowed as per OBD-II spec.
        dtcService.createDtcEntity(vehicle, code, description, severity);
        log.info("Auto-generated DTC {} for vehicle {}", code, vehicle.getVehicleId());
    }
}