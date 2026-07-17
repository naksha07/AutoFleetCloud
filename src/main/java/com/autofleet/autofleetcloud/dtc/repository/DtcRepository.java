package com.autofleet.autofleetcloud.dtc.repository;

import com.autofleet.autofleetcloud.entity.DiagnosticTroubleCode;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.DtcStatus;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DtcRepository extends JpaRepository<DiagnosticTroubleCode, Long> {

    // Basic queries
    Page<DiagnosticTroubleCode> findAllByVehicle(Vehicle vehicle, Pageable pageable);

    Page<DiagnosticTroubleCode> findAllByStatus(DtcStatus status, Pageable pageable);

    Optional<DiagnosticTroubleCode> findByCode(String code);

    // For vehicle dashboard
    List<DiagnosticTroubleCode> findAllByVehicleAndStatus(Vehicle vehicle, DtcStatus status);

    // Counts
    long countByStatus(DtcStatus status);

    long countByVehicleAndStatus(Vehicle vehicle, DtcStatus status);

    @Query("SELECT COUNT(d) FROM DiagnosticTroubleCode d WHERE d.vehicle.owner.id = :userId AND d.status = :status")
    long countByOwnerIdAndStatus(@Param("userId") Long userId, @Param("status") DtcStatus status);

    @Query("SELECT COUNT(d) FROM DiagnosticTroubleCode d WHERE d.vehicle.owner.id = :userId AND d.severity = :severity AND d.status = :status")
    long countByOwnerIdAndSeverityAndStatus(@Param("userId") Long userId,
                                            @Param("severity") AlertSeverity severity,
                                            @Param("status") DtcStatus status);

    // For recent activity
    @Query("SELECT d FROM DiagnosticTroubleCode d WHERE d.vehicle.owner.id = :userId ORDER BY d.timestamp DESC")
    Page<DiagnosticTroubleCode> findRecentByOwnerId(@Param("userId") Long userId, Pageable pageable);

    // Active DTC count for a specific vehicle
    @Query("SELECT COUNT(d) FROM DiagnosticTroubleCode d WHERE d.vehicle.id = :vehicleId AND d.status = com.autofleet.autofleetcloud.enums.DtcStatus.OPEN")
    long countActiveForVehicle(@Param("vehicleId") Long vehicleId);
}