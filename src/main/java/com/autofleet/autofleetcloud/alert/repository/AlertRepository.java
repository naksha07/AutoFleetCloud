package com.autofleet.autofleetcloud.alert.repository;

import com.autofleet.autofleetcloud.entity.Alert;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.AlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    // ===== Basic CRUD queries =====

    Page<Alert> findAllByVehicle(Vehicle vehicle, Pageable pageable);

    Page<Alert> findAllByStatus(AlertStatus status, Pageable pageable);

    Page<Alert> findAllByVehicleAndStatus(Vehicle vehicle, AlertStatus status, Pageable pageable);

    Optional<Alert> findTopByVehicleAndTypeAndStatusOrderByCreatedAtDesc(
            Vehicle vehicle, String type, AlertStatus status);

    // ===== Simple counts (used by AlertService) =====

    long countByStatus(AlertStatus status);

    long countByVehicleAndStatus(Vehicle vehicle, AlertStatus status);

    // ===== User-scoped counts (for Dashboard) =====

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.vehicle.owner.id = :userId AND a.status = :status")
    long countByOwnerIdAndStatus(@Param("userId") Long userId,
                                 @Param("status") AlertStatus status);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.vehicle.owner.id = :userId AND a.severity = :severity AND a.status = :status")
    long countByOwnerIdAndSeverityAndStatus(@Param("userId") Long userId,
                                            @Param("severity") AlertSeverity severity,
                                            @Param("status") AlertStatus status);

    // ===== Active alert counts (fully qualified enum in JPQL) =====

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.vehicle.owner.id = :userId AND a.status = com.autofleet.autofleetcloud.enums.AlertStatus.ACTIVE")
    long countActiveAlertsForUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.vehicle.id = :vehicleId AND a.status = com.autofleet.autofleetcloud.enums.AlertStatus.ACTIVE")
    long countActiveAlertsForVehicle(@Param("vehicleId") Long vehicleId);

    // ===== Recent activity feeds =====

    @Query("SELECT a FROM Alert a WHERE a.vehicle.owner.id = :userId ORDER BY a.createdAt DESC")
    Page<Alert> findRecentAlertsByOwnerId(@Param("userId") Long userId, Pageable pageable);
}