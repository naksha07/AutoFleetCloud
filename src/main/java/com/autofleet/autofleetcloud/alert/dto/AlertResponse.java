package com.autofleet.autofleetcloud.alert.dto;

import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.AlertStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertResponse {
    private Long id;
    private String vehicleId;
    private AlertSeverity severity;
    private String type;
    private String message;
    private AlertStatus status;
    private LocalDateTime createdAt;
}