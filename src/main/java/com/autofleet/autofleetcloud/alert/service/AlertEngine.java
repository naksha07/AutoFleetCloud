package com.autofleet.autofleetcloud.alert.service;

import com.autofleet.autofleetcloud.alert.repository.AlertRepository;
import com.autofleet.autofleetcloud.common.config.AlertProperties;
import com.autofleet.autofleetcloud.entity.Alert;
import com.autofleet.autofleetcloud.entity.Telemetry;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.AlertStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertEngine {

    private final AlertRepository alertRepository;
    private final AlertProperties alertProperties;

    /**
     * Evaluate a telemetry record against all rules and create alerts if needed.
     * It avoids creating duplicate active alerts for the same condition.
     */
    @Transactional
    public void evaluateTelemetry(Telemetry telemetry) {
        Vehicle vehicle = telemetry.getVehicle();

        // Rule 1: Overspeed
        checkSpeed(telemetry, vehicle);

        // Rule 2: Engine Overheating
        checkEngineTemp(telemetry, vehicle);

        // Rule 3: Low Fuel
        checkLowFuel(telemetry, vehicle);

        // Rule 4: Low Battery
        checkLowBattery(telemetry, vehicle);

        // Rule 5: High RPM
        checkHighRpm(telemetry, vehicle);
    }

    private void checkSpeed(Telemetry telemetry, Vehicle vehicle) {
        double speed = telemetry.getSpeed();
        int threshold = alertProperties.getOverspeedThreshold();
        if (speed > threshold) {
            createAlertIfNotActive(vehicle, "OVERSPEED", AlertSeverity.HIGH,
                    "Vehicle speed exceeded " + threshold + " km/h (actual: " + speed + ")");
        }
    }

    private void checkEngineTemp(Telemetry telemetry, Vehicle vehicle) {
        double temp = telemetry.getEngineTemperature();
        int threshold = alertProperties.getEngineTempThreshold();
        if (temp > threshold) {
            createAlertIfNotActive(vehicle, "OVERHEATING", AlertSeverity.CRITICAL,
                    "Engine temperature exceeded " + threshold + "°C (actual: " + temp + ")");
        }
    }

    private void checkLowFuel(Telemetry telemetry, Vehicle vehicle) {
        double fuel = telemetry.getFuelPercentage();
        int threshold = alertProperties.getLowFuelThreshold();
        if (fuel < threshold) {
            createAlertIfNotActive(vehicle, "LOW_FUEL", AlertSeverity.MEDIUM,
                    "Fuel level below " + threshold + "% (actual: " + fuel + "%)");
        }
    }

    private void checkLowBattery(Telemetry telemetry, Vehicle vehicle) {
        double battery = telemetry.getBatteryPercentage();
        int threshold = alertProperties.getLowBatteryThreshold();
        if (battery < threshold) {
            createAlertIfNotActive(vehicle, "LOW_BATTERY", AlertSeverity.HIGH,
                    "Battery level below " + threshold + "% (actual: " + battery + "%)");
        }
    }

    private void checkHighRpm(Telemetry telemetry, Vehicle vehicle) {
        int rpm = telemetry.getRpm();
        int threshold = alertProperties.getHighRpmThreshold();
        if (rpm > threshold) {
            createAlertIfNotActive(vehicle, "HIGH_RPM", AlertSeverity.MEDIUM,
                    "RPM exceeded " + threshold + " (actual: " + rpm + ")");
        }
    }

    /**
     * Create a new alert only if there is no active (UNRESOLVED) alert
     * of the same type for this vehicle.
     */
    private void createAlertIfNotActive(Vehicle vehicle, String type, AlertSeverity severity, String message) {
        // Check for an existing active alert of this type
        Optional<Alert> existingActive = alertRepository
                .findTopByVehicleAndTypeAndStatusOrderByCreatedAtDesc(vehicle, type, AlertStatus.ACTIVE);

        if (existingActive.isPresent()) {
            log.debug("Active alert already exists for vehicle {} type {} – skipping duplicate", vehicle.getVehicleId(), type);
            return;
        }

        // Create new alert
        Alert alert = Alert.builder()
                .vehicle(vehicle)
                .type(type)
                .severity(severity)
                .message(message)
                .status(AlertStatus.ACTIVE)
                .build();

        alertRepository.save(alert);
        log.info("Alert created for vehicle {}: {} – {}", vehicle.getVehicleId(), type, message);
    }
}