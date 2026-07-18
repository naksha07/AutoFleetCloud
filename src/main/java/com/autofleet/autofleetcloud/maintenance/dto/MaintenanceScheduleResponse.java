package com.autofleet.autofleetcloud.maintenance.dto;

import com.autofleet.autofleetcloud.enums.MaintenanceStatus;
import com.autofleet.autofleetcloud.enums.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceScheduleResponse {
    private Long id;
    private String vehicleId;
    private ServiceType serviceType;
    private String description;
    private Long dueMileage;
    private LocalDate dueDate;
    private MaintenanceStatus status;
    private LocalDateTime createdAt;
    private LocalDate completedDate;
}