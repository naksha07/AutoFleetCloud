package com.autofleet.autofleetcloud.notification.controller;

import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.notification.dto.NotificationRequest;
import com.autofleet.autofleetcloud.notification.dto.NotificationResponse;
import com.autofleet.autofleetcloud.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "Vehicle notification management")
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "Create a notification (manual)")
    @PostMapping
    public ResponseEntity<ApiResult<NotificationResponse>> createNotification(
            @Valid @RequestBody NotificationRequest request) {
        log.info("Manual notification creation for vehicle: {}", request.getVehicleId());
        NotificationResponse response = notificationService.createNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResult.success("Notification created", response));
    }

    @Operation(summary = "Get all notifications (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResult<Page<NotificationResponse>>> getAllNotifications(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching all notifications (admin)");
        return ResponseEntity.ok(ApiResult.success("Notifications retrieved",
                notificationService.getAllNotifications(pageable)));
    }

    @Operation(summary = "Get notifications for a vehicle")
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResult<Page<NotificationResponse>>> getNotificationsForVehicle(
            @PathVariable String vehicleId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching notifications for vehicle: {}", vehicleId);
        return ResponseEntity.ok(ApiResult.success("Notifications retrieved",
                notificationService.getNotificationsForVehicle(vehicleId, pageable)));
    }

    @Operation(summary = "Get unread notifications")
    @GetMapping("/unread")
    public ResponseEntity<ApiResult<Page<NotificationResponse>>> getUnreadNotifications(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching unread notifications");
        return ResponseEntity.ok(ApiResult.success("Unread notifications retrieved",
                notificationService.getUnreadNotifications(pageable)));
    }

    @Operation(summary = "Mark notification as read")
    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResult<NotificationResponse>> markAsRead(@PathVariable Long id) {
        log.info("Marking notification as read: {}", id);
        return ResponseEntity.ok(ApiResult.success("Notification marked as read",
                notificationService.markAsRead(id)));
    }

    @Operation(summary = "Delete notification (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResult<Void>> deleteNotification(@PathVariable Long id) {
        log.info("Deleting notification: {}", id);
        notificationService.deleteNotification(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResult.success("Notification deleted"));
    }
}