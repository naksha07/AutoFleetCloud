package com.autofleet.autofleetcloud.vehicle.repository;

import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // ---- Existing custom methods ----

    Optional<Vehicle> findByVehicleId(String vehicleId);

    Optional<Vehicle> findByVin(String vin);

    boolean existsByVehicleId(String vehicleId);

    boolean existsByVin(String vin);

    Page<Vehicle> findAllByStatus(VehicleStatus status, Pageable pageable);

    // ---- NEW aggregation methods for Dashboard ----

    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.owner.id = :userId")
    long countByOwnerId(@Param("userId") Long userId);

    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.owner.id = :userId AND v.status = :status")
    long countByOwnerIdAndStatus(@Param("userId") Long userId, @Param("status") VehicleStatus status);

    @Query("SELECT v FROM Vehicle v WHERE v.owner.id = :userId")
    List<Vehicle> findAllByOwnerId(@Param("userId") Long userId);

    long countAllByStatus(VehicleStatus status);
}