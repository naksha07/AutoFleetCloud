package com.autofleet.autofleetcloud.vehicle.service;

import com.autofleet.autofleetcloud.common.exception.DuplicateVehicleException;
import com.autofleet.autofleetcloud.common.exception.VehicleNotFoundException;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.VehicleStatus;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.vehicle.dto.VehicleRequest;
import com.autofleet.autofleetcloud.vehicle.dto.VehicleResponse;
import com.autofleet.autofleetcloud.vehicle.dto.VehicleUpdateRequest;
import com.autofleet.autofleetcloud.vehicle.mapper.VehicleMapper;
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
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final VehicleMapper vehicleMapper;

    /**
     * Retrieves the currently authenticated user from the SecurityContext.
     *
     * @return the User entity
     * @throws RuntimeException if the user is not found in the database
     */
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in database"));
    }

    /**
     * Creates a new vehicle and associates it with the authenticated user.
     *
     * @param request the vehicle data
     * @return the created vehicle as a response DTO
     * @throws DuplicateVehicleException if vehicleId or VIN already exists
     */
    @Transactional
    public VehicleResponse createVehicle(VehicleRequest request) {
        log.info("Creating vehicle with vehicleId: {}", request.getVehicleId());

        if (vehicleRepository.existsByVehicleId(request.getVehicleId())) {
            log.warn("Duplicate vehicleId: {}", request.getVehicleId());
            throw new DuplicateVehicleException("Vehicle ID already exists: " + request.getVehicleId());
        }
        if (vehicleRepository.existsByVin(request.getVin())) {
            log.warn("Duplicate VIN: {}", request.getVin());
            throw new DuplicateVehicleException("VIN already exists: " + request.getVin());
        }

        User currentUser = getCurrentUser();

        Vehicle vehicle = Vehicle.builder()
                .vehicleId(request.getVehicleId())
                .vin(request.getVin())
                .manufacturer(request.getManufacturer())
                .model(request.getModel())
                .year(request.getYear())
                .ownerName(request.getOwnerName())
                .registrationNumber(request.getRegistrationNumber())
                .status(VehicleStatus.OFFLINE) // default status
                .owner(currentUser)
                .build();

        Vehicle saved = vehicleRepository.save(vehicle);
        log.info("Vehicle created successfully with ID: {}", saved.getId());
        return vehicleMapper.toResponse(saved);
    }

    /**
     * Retrieves all vehicles with pagination and sorting.
     *
     * @param pageable pagination and sort parameters
     * @return a paginated list of vehicle responses
     */
    public Page<VehicleResponse> getAllVehicles(Pageable pageable) {
        log.debug("Fetching all vehicles with pagination: page={}, size={}",
                pageable.getPageNumber(), pageable.getPageSize());
        return vehicleRepository.findAll(pageable)
                .map(vehicleMapper::toResponse);
    }

    /**
     * Retrieves a single vehicle by its database ID.
     *
     * @param id the vehicle ID
     * @return the vehicle response DTO
     * @throws VehicleNotFoundException if no vehicle exists with the given ID
     */
    public VehicleResponse getVehicleById(Long id) {
        log.debug("Fetching vehicle by ID: {}", id);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Vehicle not found with ID: {}", id);
                    return new VehicleNotFoundException("Vehicle not found with id: " + id);
                });
        return vehicleMapper.toResponse(vehicle);
    }

    /**
     * Updates an existing vehicle. Only the fields provided in the request will be updated.
     *
     * @param id      the ID of the vehicle to update
     * @param request the update data (optional fields)
     * @return the updated vehicle response DTO
     * @throws VehicleNotFoundException  if the vehicle does not exist
     * @throws DuplicateVehicleException if the new VIN is already used by another vehicle
     */
    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleUpdateRequest request) {
        log.info("Updating vehicle with ID: {}", id);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Vehicle not found with ID: {}", id);
                    return new VehicleNotFoundException("Vehicle not found with id: " + id);
                });

        if (request.getVin() != null && !request.getVin().isEmpty()) {
            if (!request.getVin().equals(vehicle.getVin()) &&
                    vehicleRepository.existsByVin(request.getVin())) {
                log.warn("Duplicate VIN on update: {}", request.getVin());
                throw new DuplicateVehicleException("VIN already exists: " + request.getVin());
            }
            vehicle.setVin(request.getVin());
        }
        if (request.getManufacturer() != null) {
            vehicle.setManufacturer(request.getManufacturer());
        }
        if (request.getModel() != null) {
            vehicle.setModel(request.getModel());
        }
        if (request.getYear() != null) {
            vehicle.setYear(request.getYear());
        }
        if (request.getOwnerName() != null) {
            vehicle.setOwnerName(request.getOwnerName());
        }
        if (request.getRegistrationNumber() != null) {
            vehicle.setRegistrationNumber(request.getRegistrationNumber());
        }
        if (request.getStatus() != null) {
            vehicle.setStatus(request.getStatus());
        }

        Vehicle updated = vehicleRepository.save(vehicle);
        log.info("Vehicle updated successfully with ID: {}", updated.getId());
        return vehicleMapper.toResponse(updated);
    }

    /**
     * Deletes a vehicle by its ID.
     * This method is protected by RBAC – only ADMINs can call it.
     *
     * @param id the ID of the vehicle to delete
     * @throws VehicleNotFoundException if the vehicle does not exist
     */
    @Transactional
    public void deleteVehicle(Long id) {
        log.info("Deleting vehicle with ID: {}", id);
        if (!vehicleRepository.existsById(id)) {
            log.error("Vehicle not found with ID: {}", id);
            throw new VehicleNotFoundException("Vehicle not found with id: " + id);
        }
        vehicleRepository.deleteById(id);
        log.info("Vehicle deleted successfully with ID: {}", id);
    }

    /**
     * Retrieves all vehicles filtered by status, with pagination.
     *
     * @param status   the vehicle status
     * @param pageable pagination parameters
     * @return a paginated list of vehicle responses
     */
    public Page<VehicleResponse> getVehiclesByStatus(VehicleStatus status, Pageable pageable) {
        log.debug("Fetching vehicles by status: {}", status);
        return vehicleRepository.findAllByStatus(status, pageable)
                .map(vehicleMapper::toResponse);
    }

    /**
     * Retrieves a vehicle by its custom vehicleId.
     *
     * @param vehicleId the custom vehicle ID
     * @return the vehicle response DTO
     * @throws VehicleNotFoundException if the vehicleId does not exist
     */
    public VehicleResponse getVehicleByVehicleId(String vehicleId) {
        log.debug("Fetching vehicle by vehicleId: {}", vehicleId);
        Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                .orElseThrow(() -> {
                    log.error("Vehicle not found with vehicleId: {}", vehicleId);
                    return new VehicleNotFoundException("Vehicle not found with vehicleId: " + vehicleId);
                });
        return vehicleMapper.toResponse(vehicle);
    }

    /**
     * Retrieves a vehicle by its VIN.
     *
     * @param vin the Vehicle Identification Number
     * @return the vehicle response DTO
     * @throws VehicleNotFoundException if the VIN does not exist
     */
    public VehicleResponse getVehicleByVin(String vin) {
        log.debug("Fetching vehicle by VIN: {}", vin);
        Vehicle vehicle = vehicleRepository.findByVin(vin)
                .orElseThrow(() -> {
                    log.error("Vehicle not found with VIN: {}", vin);
                    return new VehicleNotFoundException("Vehicle not found with VIN: " + vin);
                });
        return vehicleMapper.toResponse(vehicle);
    }

    /**
     * Updates a vehicle's status to ONLINE.
     * This is called when telemetry is received for the vehicle.
     *
     * @param vehicleId the custom vehicle ID
     * @throws VehicleNotFoundException if the vehicleId does not exist
     */
    @Transactional
    public void updateVehicleStatusToOnline(String vehicleId) {
        log.info("Updating vehicle status to ONLINE for vehicleId: {}", vehicleId);
        Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId)
                .orElseThrow(() -> {
                    log.error("Vehicle not found with vehicleId: {}", vehicleId);
                    return new VehicleNotFoundException("Vehicle not found with vehicleId: " + vehicleId);
                });

        if (vehicle.getStatus() != VehicleStatus.ONLINE) {
            vehicle.setStatus(VehicleStatus.ONLINE);
            vehicleRepository.save(vehicle);
            log.info("Vehicle {} status updated to ONLINE", vehicleId);
        } else {
            log.debug("Vehicle {} is already ONLINE", vehicleId);
        }
    }
}