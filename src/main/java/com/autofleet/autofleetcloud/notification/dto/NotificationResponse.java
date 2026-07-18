package com.autofleet.autofleetcloud.notification.dto;

import com.autofleet.autofleetcloud.enums.NotificationPriority;
import com.autofleet.autofleetcloud.enums.NotificationStatus;
import com.autofleet.autofleetcloud.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String vehicleId;
    private NotificationType type;
    private String title;
    private String message;
    private NotificationPriority priority;
    private NotificationStatus status;
    private String channel;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
}