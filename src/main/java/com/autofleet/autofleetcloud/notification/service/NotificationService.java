package com.autofleet.autofleetcloud.notification.service;

import com.autofleet.autofleetcloud.common.exception.UnauthorizedVehicleAccessException;
import com.autofleet.autofleetcloud.common.exception.VehicleNotFoundException;
import com.autofleet.autofleetcloud.entity.Notification;
import com.autofleet.autofleetcloud.entity.User;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.NotificationPriority;
import com.autofleet.autofleetcloud.enums.NotificationStatus;
import com.autofleet.autofleetcloud.enums.NotificationType;
import com.autofleet.autofleetcloud.notification.dto.NotificationRequest;
import com.autofleet.autofleetcloud.notification.dto.NotificationResponse;
import com.autofleet.autofleetcloud.notification.mapper.NotificationMapper;
import com.autofleet.autofleetcloud.notification.repository.NotificationRepository;
import com.autofleet.autofleetcloud.repository.UserRepository;
import com.autofleet.autofleetcloud.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;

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

    // ===== Create Notification (Manual) =====
    @Transactional
    public NotificationResponse createNotification(NotificationRequest request) {
        log.info("Creating notification for vehicle: {}", request.getVehicleId());
        Vehicle vehicle = getVehicleAndCheckOwnership(request.getVehicleId());
        Notification notification = notificationMapper.toEntity(request, vehicle);
        Notification saved = notificationRepository.save(notification);
        log.info("Notification created with ID: {}", saved.getId());
        return notificationMapper.toResponse(saved);
    }

    // ===== Create Notification (Auto-generated) =====
    @Transactional
    public Notification createNotificationEntity(Vehicle vehicle, NotificationType type,
                                                 String title, String message,
                                                 NotificationPriority priority, String channel) {
        log.info("Auto-creating notification for vehicle: {}", vehicle.getVehicleId());
        Notification notification = Notification.builder()
                .vehicle(vehicle)
                .type(type)
                .title(title)
                .message(message)
                .priority(priority)
                .status(NotificationStatus.UNREAD)
                .channel(channel != null ? channel : "IN_APP")
                .build();
        return notificationRepository.save(notification);
    }

    // ===== Get All Notifications =====
    public Page<NotificationResponse> getAllNotifications(Pageable pageable) {
        return notificationRepository.findAll(pageable)
                .map(notificationMapper::toResponse);
    }

    // ===== Get Notifications for a Vehicle =====
    public Page<NotificationResponse> getNotificationsForVehicle(String vehicleId, Pageable pageable) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return notificationRepository.findAllByVehicle(vehicle, pageable)
                .map(notificationMapper::toResponse);
    }

    // ===== Get Unread Notifications =====
    public Page<NotificationResponse> getUnreadNotifications(Pageable pageable) {
        return notificationRepository.findAllByStatus(NotificationStatus.UNREAD, pageable)
                .map(notificationMapper::toResponse);
    }

    // ===== Mark Notification as Read =====
    @Transactional
    public NotificationResponse markAsRead(Long id) {
        log.info("Marking notification {} as READ", id);
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));

        User currentUser = getCurrentUser();
        if (!notification.getVehicle().getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedVehicleAccessException("You don't own this vehicle");
        }

        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());
        Notification updated = notificationRepository.save(notification);
        log.info("Notification {} marked as READ", id);
        return notificationMapper.toResponse(updated);
    }

    // ===== Delete Notification (Admin only) =====
    @Transactional
    public void deleteNotification(Long id) {
        log.info("Deleting notification: {}", id);
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        notificationRepository.delete(notification);
        log.info("Notification {} deleted", id);
    }

    // ===== Counts for Dashboard =====
    public long countUnreadForUser(Long userId) {
        return notificationRepository.countByOwnerIdAndStatus(userId, NotificationStatus.UNREAD);
    }

    public long countByOwnerIdAndPriorityAndStatus(Long userId, NotificationPriority priority, NotificationStatus status) {
        if (priority == null) {
            // Use the count without priority filter
            return notificationRepository.countByOwnerIdAndStatus(userId, status);
        }
        return notificationRepository.countByOwnerIdAndPriorityAndStatus(userId, priority, status);
    }

    public long countUnreadForVehicle(String vehicleId) {
        Vehicle vehicle = getVehicleAndCheckOwnership(vehicleId);
        return notificationRepository.countByVehicleAndStatus(vehicle, NotificationStatus.UNREAD);
    }
}