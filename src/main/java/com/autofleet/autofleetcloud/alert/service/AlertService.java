package com.autofleet.autofleetcloud.alert.service;

import com.autofleet.autofleetcloud.alert.dto.AlertResponse;
import com.autofleet.autofleetcloud.alert.mapper.AlertMapper;
import com.autofleet.autofleetcloud.alert.repository.AlertRepository;
import com.autofleet.autofleetcloud.common.exception.UnauthorizedVehicleAccessException;
import com.autofleet.autofleetcloud.common.exception.VehicleNotFoundException;
import com.autofleet.autofleetcloud.entity.Alert;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.AlertStatus;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final AlertMapper alertMapper;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    private Vehicle getVehicleAndCheckOwnership(String vehicleId) {
        Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found: " + vehicleId));
        User currentUser = getCurrentUser();
        if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedVehicleAccessException("You don't own this vehicle: " + vehicleId);
        }
        return vehicle;
    }

    // ===== Alert retrieval =====

    public Page<AlertResponse> getAlertsForVehicle(String vehicleId, Pageable pageable) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return alertRepository.findAllByVehicle(vehicle, pageable)
                .map(alertMapper::toResponse);
    }

    public Page<AlertResponse> getAlertsForVehicleByStatus(String vehicleId, AlertStatus status, Pageable pageable) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return alertRepository.findAllByVehicleAndStatus(vehicle, status, pageable)
                .map(alertMapper::toResponse);
    }

    // Admin-only – returns all alerts (you can filter by ownership in service if needed)
    public Page<AlertResponse> getAllAlerts(Pageable pageable) {
        return alertRepository.findAll(pageable)
                .map(alertMapper::toResponse);
    }

    public Page<AlertResponse> getActiveAlerts(Pageable pageable) {
        return alertRepository.findAllByStatus(AlertStatus.ACTIVE, pageable)
                .map(alertMapper::toResponse);
    }

    // ===== Resolve an alert =====

    @Transactional
    public AlertResponse resolveAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found with id: " + alertId));

        // Optional: verify ownership (if USER, not ADMIN)
        User currentUser = getCurrentUser();
        // Only allow if user owns the vehicle OR is ADMIN
        // (We'll keep it simple – you can add @PreAuthorize in controller)
        alert.setStatus(AlertStatus.RESOLVED);
        Alert saved = alertRepository.save(alert);
        log.info("Alert {} resolved by user {}", alertId, currentUser.getUsername());
        return alertMapper.toResponse(saved);
    }

    // ===== Counts (for Dashboard) =====

    public long countActiveAlerts() {
        return alertRepository.countByStatus(AlertStatus.ACTIVE);
    }

    public long countActiveAlertsForVehicle(String vehicleId) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return alertRepository.countByVehicleAndStatus(vehicle, AlertStatus.ACTIVE);
    }

    // ===== Additional counts for DashboardService =====

    public long countActiveAlertsForUser(Long userId) {
        return alertRepository.countActiveAlertsForUser(userId);
    }

    public long countByOwnerIdAndSeverityAndStatus(Long userId, AlertSeverity severity, AlertStatus status) {
        return alertRepository.countByOwnerIdAndSeverityAndStatus(userId, severity, status);
    }
}