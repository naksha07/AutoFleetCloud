package com.autofleet.autofleetcloud.dtc.service;

import com.autofleet.autofleetcloud.common.exception.UnauthorizedVehicleAccessException;
import com.autofleet.autofleetcloud.common.exception.VehicleNotFoundException;
import com.autofleet.autofleetcloud.dtc.dto.DtcRequest;
import com.autofleet.autofleetcloud.dtc.dto.DtcResponse;
import com.autofleet.autofleetcloud.dtc.dto.DtcResolveRequest;
import com.autofleet.autofleetcloud.dtc.mapper.DtcMapper;
import com.autofleet.autofleetcloud.dtc.repository.DtcRepository;
import com.autofleet.autofleetcloud.entity.DiagnosticTroubleCode;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.DtcStatus;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class DtcService {

    private final DtcRepository dtcRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final DtcMapper dtcMapper;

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

    // ===== Manual DTC Creation =====
    @Transactional
    public DtcResponse createDtc(DtcRequest request) {
        log.info("Creating DTC for vehicle: {}, code: {}", request.getVehicleId(), request.getCode());
        Vehicle vehicle = getVehicleAndCheckOwnership(request.getVehicleId());

        DiagnosticTroubleCode dtc = DiagnosticTroubleCode.builder()
                .code(request.getCode())
                .description(request.getDescription())
                .severity(request.getSeverity())
                .status(DtcStatus.OPEN)
                .timestamp(LocalDateTime.now())
                .vehicle(vehicle)
                .build();

        DiagnosticTroubleCode saved = dtcRepository.save(dtc);
        log.info("DTC created with ID: {}", saved.getId());
        return dtcMapper.toResponse(saved);
    }

    // ===== Auto-generation from Telemetry (used by DtcEngine) =====
    @Transactional
    public DiagnosticTroubleCode createDtcEntity(Vehicle vehicle, String code, String description, AlertSeverity severity) {
        log.info("Auto-creating DTC for vehicle: {}, code: {}", vehicle.getVehicleId(), code);
        DiagnosticTroubleCode dtc = DiagnosticTroubleCode.builder()
                .code(code)
                .description(description)
                .severity(severity)
                .status(DtcStatus.OPEN)
                .timestamp(LocalDateTime.now())
                .vehicle(vehicle)
                .build();
        return dtcRepository.save(dtc);
    }

    // ===== Resolve DTC =====
    @Transactional
    public DtcResponse resolveDtc(Long id, DtcResolveRequest request) {
        log.info("Resolving DTC with ID: {}", id);
        DiagnosticTroubleCode dtc = dtcRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("DTC not found with id: " + id));

        User currentUser = getCurrentUser();
        if (!dtc.getVehicle().getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedVehicleAccessException("You don't own this vehicle");
        }

        dtc.setStatus(request.getStatus());
        DiagnosticTroubleCode updated = dtcRepository.save(dtc);
        log.info("DTC {} status updated to {}", id, request.getStatus());
        return dtcMapper.toResponse(updated);
    }

    // ===== Get All DTCs (Admin only) =====
    public Page<DtcResponse> getAllDtcs(Pageable pageable) {
        return dtcRepository.findAll(pageable)
                .map(dtcMapper::toResponse);
    }

    // ===== Get DTCs for a Vehicle =====
    public Page<DtcResponse> getDtcsForVehicle(String vehicleId, Pageable pageable) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return dtcRepository.findAllByVehicle(vehicle, pageable)
                .map(dtcMapper::toResponse);
    }

    // ===== Search by Code =====
    public DtcResponse getDtcByCode(String code) {
        DiagnosticTroubleCode dtc = dtcRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("DTC not found with code: " + code));
        User currentUser = getCurrentUser();
        if (!dtc.getVehicle().getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedVehicleAccessException("You don't own this vehicle");
        }
        return dtcMapper.toResponse(dtc);
    }

    // ===== Get Active DTCs =====
    public Page<DtcResponse> getActiveDtcs(Pageable pageable) {
        return dtcRepository.findAllByStatus(DtcStatus.OPEN, pageable)
                .map(dtcMapper::toResponse);
    }

    // ===== Delete DTC (Admin only) =====
    @Transactional
    public void deleteDtc(Long id) {
        log.info("Deleting DTC with ID: {}", id);
        DiagnosticTroubleCode dtc = dtcRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("DTC not found with id: " + id));
        dtcRepository.delete(dtc);
        log.info("DTC deleted with ID: {}", id);
    }

    // ===== COUNT methods for Dashboard =====

    // Count active DTCs for a specific vehicle
    public long countActiveDtcsForVehicle(String vehicleId) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return dtcRepository.countByVehicleAndStatus(vehicle, DtcStatus.OPEN);
    }

    // Count active DTCs for a user (all their vehicles)
    public long countActiveDtcsForUser(Long userId) {
        return dtcRepository.countByOwnerIdAndStatus(userId, DtcStatus.OPEN);
    }

    // Count by owner, severity, and status
    public long countByOwnerIdAndSeverityAndStatus(Long userId, AlertSeverity severity, DtcStatus status) {
        return dtcRepository.countByOwnerIdAndSeverityAndStatus(userId, severity, status);
    }

    // ===== FIX: Missing method used by DashboardService =====
    public long countByOwnerIdAndStatus(Long userId, DtcStatus status) {
        return dtcRepository.countByOwnerIdAndStatus(userId, status);
    }
}