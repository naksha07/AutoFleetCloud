package com.autofleet.autofleetcloud.dtc.service;

import com.autofleet.autofleetcloud.common.config.AlertProperties;
import com.autofleet.autofleetcloud.entity.DiagnosticTroubleCode;
import com.autofleet.autofleetcloud.entity.Telemetry;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.ServiceType;
import com.autofleet.autofleetcloud.maintenance.service.MaintenanceService;
import com.autofleet.autofleetcloud.notification.service.NotificationEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DtcEngine {

    private final DtcService dtcService;
    private final AlertProperties alertProperties;
    private final NotificationEngine notificationEngine;   // NEW
    private final MaintenanceService maintenanceService;    // NEW

    public void evaluateTelemetry(Telemetry telemetry) {
        Vehicle vehicle = telemetry.getVehicle();

        // Engine overheating
        if (telemetry.getEngineTemperature() > alertProperties.getEngineTempThreshold()) {
            createDtcIfNotActive(vehicle, "P0217", "Engine Overheating", AlertSeverity.CRITICAL);
        }

        // Low battery
        if (telemetry.getBatteryPercentage() < alertProperties.getLowBatteryThreshold()) {
            createDtcIfNotActive(vehicle, "P0562", "Low System Voltage", AlertSeverity.HIGH);
        }

        // High RPM
        if (telemetry.getRpm() > alertProperties.getHighRpmThreshold()) {
            createDtcIfNotActive(vehicle, "P0219", "Engine Overspeed", AlertSeverity.MEDIUM);
        }

        // Low fuel
        if (telemetry.getFuelPercentage() < alertProperties.getLowFuelThreshold()) {
            createDtcIfNotActive(vehicle, "P0463", "Fuel Level Sensor", AlertSeverity.LOW);
        }

        // Overspeed (180+)
        if (telemetry.getSpeed() > 180) {
            createDtcIfNotActive(vehicle, "P0500", "Vehicle Speed Sensor", AlertSeverity.HIGH);
        }
    }

    private void createDtcIfNotActive(Vehicle vehicle, String code, String description, AlertSeverity severity) {
        // Create the DTC
        DiagnosticTroubleCode saved = dtcService.createDtcEntity(vehicle, code, description, severity);
        log.info("Auto-generated DTC {} for vehicle {}", code, vehicle.getVehicleId());

        // NEW: Create notification from DTC
        notificationEngine.processDtc(saved);

        // NEW: Create maintenance schedule if applicable
        if ("P0217".equals(code)) { // Engine Overheating
            maintenanceService.createScheduleFromDtc(
                    vehicle,
                    ServiceType.COOLING_SYSTEM_INSPECTION,
                    "Engine overheating detected – cooling system inspection required"
            );
        } else if ("P0562".equals(code)) { // Low Battery
            maintenanceService.createScheduleFromDtc(
                    vehicle,
                    ServiceType.BATTERY_INSPECTION,
                    "Low battery voltage detected – battery inspection required"
            );
        } else if ("P0463".equals(code)) { // Fuel Level Sensor
            maintenanceService.createScheduleFromDtc(
                    vehicle,
                    ServiceType.GENERAL_SERVICE,
                    "Fuel level sensor issue detected – inspection recommended"
            );
        } else if ("P0500".equals(code)) { // Vehicle Speed Sensor
            maintenanceService.createScheduleFromDtc(
                    vehicle,
                    ServiceType.GENERAL_SERVICE,
                    "Vehicle speed sensor issue detected – inspection recommended"
            );
        }
    }
}