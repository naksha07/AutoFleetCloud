package com.autofleet.autofleetcloud.vehicle.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRequest {

    @NotBlank(message = "Vehicle ID is required")
    private String vehicleId;

    @Size(min = 17, max = 17, message = "VIN must be exactly 17 characters")
    @NotBlank(message = "VIN is required")
    private String vin;

    @NotBlank(message = "Manufacturer is required")
    private String manufacturer;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Year is required")
    @Min(value = 1886, message = "Year must be at least 1886")
    private Integer year;

    @NotBlank(message = "Owner name is required")
    private String ownerName;

    @NotBlank(message = "Registration number is required")
    private String registrationNumber;
}