package com.autofleet.autofleetcloud.vehicle.repository;

import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVehicleId(String vehicleId);

    Optional<Vehicle> findByVin(String vin);

    boolean existsByVehicleId(String vehicleId);

    boolean existsByVin(String vin);

    Page<Vehicle> findAllByStatus(VehicleStatus status, Pageable pageable);
}