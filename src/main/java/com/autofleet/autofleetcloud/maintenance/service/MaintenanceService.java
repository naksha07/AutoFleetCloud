package com.autofleet.autofleetcloud.maintenance.service;

import com.autofleet.autofleetcloud.common.exception.UnauthorizedVehicleAccessException;
import com.autofleet.autofleetcloud.common.exception.VehicleNotFoundException;
import com.autofleet.autofleetcloud.entity.MaintenanceSchedule;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.MaintenanceStatus;
import com.autofleet.autofleetcloud.enums.ServiceType;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceScheduleRequest;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceScheduleResponse;
import com.autofleet.autofleetcloud.maintenance.mapper.MaintenanceMapper;
import com.autofleet.autofleetcloud.maintenance.repository.MaintenanceRepository;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final MaintenanceMapper maintenanceMapper;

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

    // ===== Create Maintenance Schedule =====
    @Transactional
    public MaintenanceScheduleResponse createSchedule(MaintenanceScheduleRequest request) {
        log.info("Creating maintenance schedule for vehicle: {}", request.getVehicleId());
        Vehicle vehicle = getVehicleAndCheckOwnership(request.getVehicleId());
        MaintenanceSchedule schedule = maintenanceMapper.toEntity(request, vehicle);
        MaintenanceSchedule saved = maintenanceRepository.save(schedule);
        log.info("Maintenance schedule created with ID: {}", saved.getId());
        return maintenanceMapper.toResponse(saved);
    }

    // ===== Auto-create schedule from DTC =====
    @Transactional
    public MaintenanceSchedule createScheduleFromDtc(Vehicle vehicle, ServiceType serviceType, String description) {
        log.info("Auto-creating maintenance schedule for vehicle: {}", vehicle.getVehicleId());
        MaintenanceSchedule schedule = MaintenanceSchedule.builder()
                .vehicle(vehicle)
                .serviceType(serviceType)
                .description(description)
                .status(MaintenanceStatus.PENDING)
                .build();
        return maintenanceRepository.save(schedule);
    }

    // ===== Get All Schedules (Admin) =====
    public Page<MaintenanceScheduleResponse> getAllSchedules(Pageable pageable) {
        return maintenanceRepository.findAll(pageable)
                .map(maintenanceMapper::toResponse);
    }

    // ===== Get Schedules for a Vehicle =====
    public Page<MaintenanceScheduleResponse> getSchedulesForVehicle(String vehicleId, Pageable pageable) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return maintenanceRepository.findAllByVehicle(vehicle, pageable)
                .map(maintenanceMapper::toResponse);
    }

    // ===== Complete a Maintenance Schedule =====
    @Transactional
    public MaintenanceScheduleResponse completeSchedule(Long id) {
        log.info("Completing maintenance schedule: {}", id);
        MaintenanceSchedule schedule = maintenanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found: " + id));

        User currentUser = getCurrentUser();
        if (!schedule.getVehicle().getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedVehicleAccessException("You don't own this vehicle");
        }

        schedule.setStatus(MaintenanceStatus.COMPLETED);
        schedule.setCompletedDate(LocalDate.now());
        MaintenanceSchedule updated = maintenanceRepository.save(schedule);
        log.info("Maintenance schedule {} completed", id);
        return maintenanceMapper.toResponse(updated);
    }

    // ===== Counts for Dashboard =====
    public long countPendingForUser(Long userId) {
        return maintenanceRepository.countByOwnerIdAndStatus(userId, MaintenanceStatus.PENDING);
    }

    public long countCompletedForUser(Long userId) {
        return maintenanceRepository.countByOwnerIdAndStatus(userId, MaintenanceStatus.COMPLETED);
    }

    public long countOverdueForUser(Long userId) {
        // For simplicity, we'll count PENDING schedules where dueDate is before today
        // We can add a custom query later
        return 0;
    }
}