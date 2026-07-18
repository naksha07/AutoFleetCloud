package com.autofleet.autofleetcloud.notification.repository;

import com.autofleet.autofleetcloud.entity.Notification;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.NotificationStatus;
import com.autofleet.autofleetcloud.enums.NotificationPriority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findAllByVehicle(Vehicle vehicle, Pageable pageable);

    Page<Notification> findAllByStatus(NotificationStatus status, Pageable pageable);

    long countByStatus(NotificationStatus status);

    long countByVehicleAndStatus(Vehicle vehicle, NotificationStatus status);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.vehicle.owner.id = :userId AND n.status = :status")
    long countByOwnerIdAndStatus(@Param("userId") Long userId, @Param("status") NotificationStatus status);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.vehicle.owner.id = :userId AND n.priority = :priority AND n.status = :status")
    long countByOwnerIdAndPriorityAndStatus(@Param("userId") Long userId,
                                            @Param("priority") NotificationPriority priority,
                                            @Param("status") NotificationStatus status);

    @Query("SELECT n FROM Notification n WHERE n.vehicle.owner.id = :userId ORDER BY n.createdAt DESC")
    Page<Notification> findRecentByOwnerId(@Param("userId") Long userId, Pageable pageable);
}