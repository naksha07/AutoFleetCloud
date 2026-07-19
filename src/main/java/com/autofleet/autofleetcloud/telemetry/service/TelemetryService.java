package com.autofleet.autofleetcloud.telemetry.service;

import com.autofleet.autofleetcloud.alert.service.AlertEngine;
import com.autofleet.autofleetcloud.common.exception.UnauthorizedVehicleAccessException;
import com.autofleet.autofleetcloud.common.exception.VehicleNotFoundException;
import com.autofleet.autofleetcloud.dtc.service.DtcEngine;
import com.autofleet.autofleetcloud.entity.Telemetry;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.telemetry.dto.LatestTelemetryResponse;
import com.autofleet.autofleetcloud.telemetry.dto.LocationResponse;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryRequest;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryResponse;
import com.autofleet.autofleetcloud.telemetry.mapper.TelemetryMapper;
import com.autofleet.autofleetcloud.telemetry.repository.TelemetryRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import com.autofleet.autofleetcloud.vehicle.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelemetryService {

    private final TelemetryRepository telemetryRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final TelemetryMapper telemetryMapper;
    private final VehicleService vehicleService;
    private final AlertEngine alertEngine;
    private final DtcEngine dtcEngine;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    // ===== MAIN TELEMETRY INGESTION WITH MDC CONTEXT =====
    @Transactional
    public TelemetryResponse ingestTelemetry(TelemetryRequest request) {
        // Add business context to MDC for this request
        MDC.put("action", "TelemetryIngest");
        MDC.put("vehicleId", request.getVehicleId());

        try {
            log.info("Processing telemetry for vehicle: {}", request.getVehicleId());

            // 1. Vehicle must exist
            Vehicle vehicle = vehicleRepository.findByVehicleId(request.getVehicleId())
                    .orElseThrow(() -> {
                        log.error("Vehicle not found with vehicleId: {}", request.getVehicleId());
                        return new VehicleNotFoundException("Vehicle not found with vehicleId: " + request.getVehicleId());
                    });

            // 2. Current user must own the vehicle
            User currentUser = getCurrentUser();
            if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
                log.warn("User {} attempted to access vehicle {} owned by {}",
                        currentUser.getUsername(), request.getVehicleId(), vehicle.getOwner().getUsername());
                throw new UnauthorizedVehicleAccessException(
                        "You do not own this vehicle: " + request.getVehicleId());
            }

            // 3. Save telemetry
            Telemetry telemetry = telemetryMapper.toEntity(request, vehicle);
            Telemetry saved = telemetryRepository.save(telemetry);
            log.info("Telemetry saved with ID: {}", saved.getId());

            // 4. Update vehicle status to ONLINE
            vehicleService.updateVehicleStatusToOnline(request.getVehicleId());

            // 5. Evaluate alerts
            alertEngine.evaluateTelemetry(saved);

            // 6. Evaluate DTCs
            dtcEngine.evaluateTelemetry(saved);

            // Set status to SUCCESS before returning
            MDC.put("status", "SUCCESS");
            log.info("Telemetry ingestion completed successfully for vehicle: {}", request.getVehicleId());

            return telemetryMapper.toResponse(saved);

        } catch (Exception e) {
            MDC.put("status", "FAILURE");
            log.error("Telemetry ingestion failed for vehicle: {}", request.getVehicleId(), e);
            throw e;
        } finally {
            // Remove business-specific MDC keys to prevent context leakage across requests
            MDC.remove("action");
            MDC.remove("vehicleId");
            MDC.remove("status");
        }
    }

    // ===== GET LATEST TELEMETRY =====
    public LatestTelemetryResponse getLatestTelemetry(String vehicleId) {
        MDC.put("action", "GetLatestTelemetry");
        MDC.put("vehicleId", vehicleId);

        try {
            log.debug("Fetching latest telemetry for vehicleId: {}", vehicleId);
            Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                    .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with vehicleId: " + vehicleId));

            User currentUser = getCurrentUser();
            if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
                throw new UnauthorizedVehicleAccessException("You do not own this vehicle: " + vehicleId);
            }

            Telemetry latest = telemetryRepository.findTopByVehicleOrderByTimestampDesc(vehicle)
                    .orElseThrow(() -> new RuntimeException("No telemetry data for vehicle: " + vehicleId));

            return telemetryMapper.toLatestResponse(latest);
        } finally {
            MDC.remove("action");
            MDC.remove("vehicleId");
        }
    }

    // ===== GET LATEST LOCATION =====
    public LocationResponse getLatestLocation(String vehicleId) {
        MDC.put("action", "GetLatestLocation");
        MDC.put("vehicleId", vehicleId);

        try {
            log.debug("Fetching latest location for vehicleId: {}", vehicleId);
            Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                    .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with vehicleId: " + vehicleId));

            User currentUser = getCurrentUser();
            if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
                throw new UnauthorizedVehicleAccessException("You do not own this vehicle: " + vehicleId);
            }

            Telemetry latest = telemetryRepository.findTopByVehicleOrderByTimestampDesc(vehicle)
                    .orElseThrow(() -> new RuntimeException("No telemetry data for vehicle: " + vehicleId));

            return telemetryMapper.toLocationResponse(latest);
        } finally {
            MDC.remove("action");
            MDC.remove("vehicleId");
        }
    }

    // ===== GET TELEMETRY HISTORY =====
    public Page<TelemetryResponse> getTelemetryHistory(String vehicleId, Pageable pageable) {
        MDC.put("action", "GetTelemetryHistory");
        MDC.put("vehicleId", vehicleId);

        try {
            log.debug("Fetching telemetry history for vehicleId: {}, page: {}, size: {}",
                    vehicleId, pageable.getPageNumber(), pageable.getPageSize());

            Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                    .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with vehicleId: " + vehicleId));

            User currentUser = getCurrentUser();
            if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
                throw new UnauthorizedVehicleAccessException("You do not own this vehicle: " + vehicleId);
            }

            return telemetryRepository.findAllByVehicleOrderByTimestampDesc(vehicle, pageable)
                    .map(telemetryMapper::toResponse);
        } finally {
            MDC.remove("action");
            MDC.remove("vehicleId");
        }
    }

    // ===== GET TELEMETRY HISTORY BETWEEN DATES =====
    public Page<TelemetryResponse> getTelemetryHistoryBetweenDates(
            String vehicleId, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        MDC.put("action", "GetTelemetryHistoryByDate");
        MDC.put("vehicleId", vehicleId);

        try {
            log.debug("Fetching telemetry history between {} and {} for vehicleId: {}", start, end, vehicleId);

            Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                    .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with vehicleId: " + vehicleId));

            User currentUser = getCurrentUser();
            if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
                throw new UnauthorizedVehicleAccessException("You do not own this vehicle: " + vehicleId);
            }

            return telemetryRepository.findTelemetryBetweenDates(vehicle, start, end, pageable)
                    .map(telemetryMapper::toResponse);
        } finally {
            MDC.remove("action");
            MDC.remove("vehicleId");
        }
    }
}