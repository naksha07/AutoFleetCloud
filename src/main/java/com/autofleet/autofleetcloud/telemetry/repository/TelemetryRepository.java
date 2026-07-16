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
}