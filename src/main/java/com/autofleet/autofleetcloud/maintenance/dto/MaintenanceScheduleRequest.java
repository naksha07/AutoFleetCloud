package com.autofleet.autofleetcloud.maintenance.dto;

import com.autofleet.autofleetcloud.enums.ServiceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceScheduleRequest {

    @NotBlank(message = "Vehicle ID is required")
    private String vehicleId;

    @NotNull(message = "Service type is required")
    private ServiceType serviceType;

    private String description;

    private Long dueMileage;

    private LocalDate dueDate;
}