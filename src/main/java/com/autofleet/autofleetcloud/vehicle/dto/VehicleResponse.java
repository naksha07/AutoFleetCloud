package com.autofleet.autofleetcloud.vehicle.dto;

import com.autofleet.autofleetcloud.enums.VehicleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private String vehicleId;
    private String vin;
    private String manufacturer;
    private String model;
    private Integer year;
    private String ownerName;
    private String registrationNumber;
    private VehicleStatus status;
    private LocalDateTime createdAt;
}