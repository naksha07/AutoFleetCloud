package com.autofleet.autofleetcloud.vehicle.mapper;

import com.autofleet.autofleetcloud.entity.Vehicle;
import com.autofleet.autofleetcloud.vehicle.dto.VehicleResponse;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

    public VehicleResponse toResponse(Vehicle vehicle) {
        if (vehicle == null) return null;
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleId(vehicle.getVehicleId())
                .vin(vehicle.getVin())
                .manufacturer(vehicle.getManufacturer())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .ownerName(vehicle.getOwnerName())
                .registrationNumber(vehicle.getRegistrationNumber())
                .status(vehicle.getStatus())
                .createdAt(vehicle.getCreatedAt())
                .build();
    }
}