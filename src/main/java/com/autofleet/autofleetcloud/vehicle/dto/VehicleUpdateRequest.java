package com.autofleet.autofleetcloud.vehicle.dto;

import com.autofleet.autofleetcloud.enums.VehicleStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleUpdateRequest {

    @Size(min = 17, max = 17, message = "VIN must be exactly 17 characters")
    private String vin;

    private String manufacturer;
    private String model;

    @Min(value = 1886, message = "Year must be at least 1886")
    private Integer year;

    private String ownerName;
    private String registrationNumber;
    private VehicleStatus status;
}