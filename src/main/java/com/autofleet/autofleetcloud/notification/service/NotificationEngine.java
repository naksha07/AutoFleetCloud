package com.autofleet.autofleetcloud.notification.service;

import com.autofleet.autofleetcloud.entity.Alert;
import com.autofleet.autofleetcloud.entity.DiagnosticTroubleCode;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.NotificationPriority;
import com.autofleet.autofleetcloud.enums.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationEngine {

    private final NotificationService notificationService;

    /**
     * Creates a notification from an Alert.
     */
    public void processAlert(Alert alert) {
        Vehicle vehicle = alert.getVehicle();
        String title = "Alert: " + alert.getType();
        String message = alert.getMessage();
        NotificationPriority priority = mapSeverityToPriority(alert.getSeverity());

        notificationService.createNotificationEntity(
                vehicle,
                NotificationType.ALERT,
                title,
                message,
                priority,
                "IN_APP"
        );

        log.info("Notification created for alert {} on vehicle {}", alert.getId(), vehicle.getVehicleId());
    }

    /**
     * Creates a notification from a DTC.
     */
    public void processDtc(DiagnosticTroubleCode dtc) {
        Vehicle vehicle = dtc.getVehicle();
        String title = "DTC: " + dtc.getCode();
        String message = dtc.getDescription();
        NotificationPriority priority = mapSeverityToPriority(dtc.getSeverity());

        notificationService.createNotificationEntity(
                vehicle,
                NotificationType.DTC,
                title,
                message,
                priority,
                "IN_APP"
        );

        log.info("Notification created for DTC {} on vehicle {}", dtc.getCode(), vehicle.getVehicleId());
    }

    private NotificationPriority mapSeverityToPriority(com.autofleet.autofleetcloud.enums.AlertSeverity severity) {
        return switch (severity) {
            case CRITICAL -> NotificationPriority.CRITICAL;
            case HIGH -> NotificationPriority.HIGH;
            case MEDIUM -> NotificationPriority.MEDIUM;
            case LOW -> NotificationPriority.LOW;
        };
    }
}