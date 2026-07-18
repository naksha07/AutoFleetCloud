package com.autofleet.autofleetcloud.maintenance.mapper;

import com.autofleet.autofleetcloud.entity.MaintenanceSchedule;
import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.enums.MaintenanceStatus;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceScheduleRequest;
import com.autofleet.autofleetcloud.maintenance.dto.MaintenanceScheduleResponse;
import org.springframework.stereotype.Component;

@Component
public class MaintenanceMapper {

    public MaintenanceSchedule toEntity(MaintenanceScheduleRequest request, Vehicle vehicle) {
        return MaintenanceSchedule.builder()
                .vehicle(vehicle)
                .serviceType(request.getServiceType())
                .description(request.getDescription())
                .dueMileage(request.getDueMileage())
                .dueDate(request.getDueDate())
                .status(MaintenanceStatus.PENDING)
                .build();
    }

    public MaintenanceScheduleResponse toResponse(MaintenanceSchedule schedule) {
        if (schedule == null) return null;
        return MaintenanceScheduleResponse.builder()
                .id(schedule.getId())
                .vehicleId(schedule.getVehicle().getVehicleId())
                .serviceType(schedule.getServiceType())
                .description(schedule.getDescription())
                .dueMileage(schedule.getDueMileage())
                .dueDate(schedule.getDueDate())
                .status(schedule.getStatus())
                .createdAt(schedule.getCreatedAt())
                .completedDate(schedule.getCompletedDate())
                .build();
    }
}