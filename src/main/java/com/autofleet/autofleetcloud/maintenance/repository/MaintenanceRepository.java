package com.autofleet.autofleetcloud.maintenance.repository;

import com.autofleet.autofleetcloud.entity.MaintenanceSchedule;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.MaintenanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MaintenanceRepository extends JpaRepository<MaintenanceSchedule, Long> {

    Page<MaintenanceSchedule> findAllByVehicle(Vehicle vehicle, Pageable pageable);

    long countByStatus(MaintenanceStatus status);

    long countByVehicleAndStatus(Vehicle vehicle, MaintenanceStatus status);

    @Query("SELECT COUNT(m) FROM MaintenanceSchedule m WHERE m.vehicle.owner.id = :userId AND m.status = :status")
    long countByOwnerIdAndStatus(@Param("userId") Long userId, @Param("status") MaintenanceStatus status);

    @Query("SELECT m FROM MaintenanceSchedule m WHERE m.vehicle.owner.id = :userId ORDER BY m.createdAt DESC")
    Page<MaintenanceSchedule> findRecentByOwnerId(@Param("userId") Long userId, Pageable pageable);
}