package com.autofleet.autofleetcloud.telemetry.repository;

import com.autofleet.autofleetcloud.entity.Telemetry;
import com.autofleet.autofleetcloud.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TelemetryRepository extends JpaRepository<Telemetry, Long> {

    // ---- Existing custom methods ----

    Optional<Telemetry> findTopByVehicleOrderByTimestampDesc(Vehicle vehicle);

    Page<Telemetry> findAllByVehicleOrderByTimestampDesc(Vehicle vehicle, Pageable pageable);

    @Query("SELECT t FROM Telemetry t WHERE t.vehicle = :vehicle AND t.timestamp BETWEEN :start AND :end ORDER BY t.timestamp DESC")
    Page<Telemetry> findTelemetryBetweenDates(
            @Param("vehicle") Vehicle vehicle,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable
    );

    @Query("SELECT AVG(t.speed) FROM Telemetry t WHERE t.vehicle = :vehicle")
    Double averageSpeed(@Param("vehicle") Vehicle vehicle);

    @Query("SELECT AVG(t.fuelPercentage) FROM Telemetry t WHERE t.vehicle = :vehicle")
    Double averageFuel(@Param("vehicle") Vehicle vehicle);

    @Query("SELECT AVG(t.batteryPercentage) FROM Telemetry t WHERE t.vehicle = :vehicle")
    Double averageBattery(@Param("vehicle") Vehicle vehicle);

    // ---- NEW aggregation methods for Dashboard ----

    // For all vehicles owned by a user
    @Query("SELECT AVG(t.speed) FROM Telemetry t WHERE t.vehicle.owner.id = :userId")
    Double averageSpeedForUser(@Param("userId") Long userId);

    @Query("SELECT AVG(t.fuelPercentage) FROM Telemetry t WHERE t.vehicle.owner.id = :userId")
    Double averageFuelForUser(@Param("userId") Long userId);

    @Query("SELECT AVG(t.batteryPercentage) FROM Telemetry t WHERE t.vehicle.owner.id = :userId")
    Double averageBatteryForUser(@Param("userId") Long userId);

    @Query("SELECT AVG(t.engineTemperature) FROM Telemetry t WHERE t.vehicle.owner.id = :userId")
    Double averageEngineTemperatureForUser(@Param("userId") Long userId);

    @Query("SELECT AVG(t.rpm) FROM Telemetry t WHERE t.vehicle.owner.id = :userId")
    Double averageRpmForUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(t) FROM Telemetry t WHERE t.vehicle.owner.id = :userId")
    long countByOwnerId(@Param("userId") Long userId);

    // For a specific vehicle (by vehicle ID)
    @Query("SELECT AVG(t.speed) FROM Telemetry t WHERE t.vehicle.id = :vehicleId")
    Double averageSpeedForVehicle(@Param("vehicleId") Long vehicleId);

    @Query("SELECT AVG(t.fuelPercentage) FROM Telemetry t WHERE t.vehicle.id = :vehicleId")
    Double averageFuelForVehicle(@Param("vehicleId") Long vehicleId);

    @Query("SELECT AVG(t.batteryPercentage) FROM Telemetry t WHERE t.vehicle.id = :vehicleId")
    Double averageBatteryForVehicle(@Param("vehicleId") Long vehicleId);

    @Query("SELECT AVG(t.engineTemperature) FROM Telemetry t WHERE t.vehicle.id = :vehicleId")
    Double averageEngineTemperatureForVehicle(@Param("vehicleId") Long vehicleId);

    @Query("SELECT AVG(t.rpm) FROM Telemetry t WHERE t.vehicle.id = :vehicleId")
    Double averageRpmForVehicle(@Param("vehicleId") Long vehicleId);

    // For recent activity feed
    @Query("SELECT t FROM Telemetry t WHERE t.vehicle.owner.id = :userId ORDER BY t.timestamp DESC")
    Page<Telemetry> findRecentTelemetryByOwnerId(@Param("userId") Long userId, Pageable pageable);
}