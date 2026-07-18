package com.autofleet.autofleetcloud.notification.mapper;

import com.autofleet.autofleetcloud.entity.Notification;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.NotificationStatus;
import com.autofleet.autofleetcloud.notification.dto.NotificationRequest;
import com.autofleet.autofleetcloud.notification.dto.NotificationResponse;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public Notification toEntity(NotificationRequest request, Vehicle vehicle) {
        return Notification.builder()
                .vehicle(vehicle)
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .priority(request.getPriority())
                .status(NotificationStatus.UNREAD)
                .channel(request.getChannel() != null ? request.getChannel() : "IN_APP")
                .build();
    }

    public NotificationResponse toResponse(Notification notification) {
        if (notification == null) return null;
        return NotificationResponse.builder()
                .id(notification.getId())
                .vehicleId(notification.getVehicle().getVehicleId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .priority(notification.getPriority())
                .status(notification.getStatus())
                .channel(notification.getChannel())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .build();
    }
}