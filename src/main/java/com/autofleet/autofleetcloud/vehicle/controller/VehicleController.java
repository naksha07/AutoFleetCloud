package com.autofleet.autofleetcloud.vehicle.controller;

import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.enums.VehicleStatus;
import com.autofleet.autofleetcloud.vehicle.dto.VehicleRequest;
import com.autofleet.autofleetcloud.vehicle.dto.VehicleResponse;
import com.autofleet.autofleetcloud.vehicle.dto.VehicleUpdateRequest;
import com.autofleet.autofleetcloud.vehicle.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Vehicle Management", description = "APIs for managing fleet vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    @Operation(summary = "Register a new vehicle", description = "Creates a new vehicle and associates it with the authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vehicle created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "409", description = "Duplicate vehicleId or VIN", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResult<VehicleResponse>> createVehicle(
            @Valid @RequestBody VehicleRequest request) {
        log.info("Received request to create vehicle with vehicleId: {}", request.getVehicleId());
        VehicleResponse response = vehicleService.createVehicle(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResult.success("Vehicle created successfully", response));
    }

    @Operation(summary = "Get all vehicles", description = "Returns a paginated list of all vehicles.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping
    public ResponseEntity<ApiResult<Page<VehicleResponse>>> getAllVehicles(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Received request to get all vehicles with pagination");
        Page<VehicleResponse> vehicles = vehicleService.getAllVehicles(pageable);
        return ResponseEntity.ok(ApiResult.success("Vehicles retrieved successfully", vehicles));
    }

    @Operation(summary = "Get vehicle by ID", description = "Returns a single vehicle by its database ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle found"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResult<VehicleResponse>> getVehicleById(@PathVariable Long id) {
        log.info("Received request to get vehicle by ID: {}", id);
        VehicleResponse response = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(ApiResult.success("Vehicle retrieved successfully", response));
    }

    @Operation(summary = "Update a vehicle", description = "Updates an existing vehicle by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle updated successfully"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "409", description = "Duplicate VIN", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResult<VehicleResponse>> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleUpdateRequest request) {
        log.info("Received request to update vehicle with ID: {}", id);
        VehicleResponse response = vehicleService.updateVehicle(id, request);
        return ResponseEntity.ok(ApiResult.success("Vehicle updated successfully", response));
    }

    @Operation(summary = "Delete a vehicle", description = "Deletes a vehicle by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Vehicle deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (requires ADMIN role)", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResult<Void>> deleteVehicle(@PathVariable Long id) {
        log.info("Received request to delete vehicle with ID: {}", id);
        vehicleService.deleteVehicle(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResult.success("Vehicle deleted successfully"));
    }

    @Operation(summary = "Get vehicles by status", description = "Returns a paginated list of vehicles filtered by status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResult<Page<VehicleResponse>>> getVehiclesByStatus(
            @PathVariable VehicleStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Received request to get vehicles by status: {}", status);
        Page<VehicleResponse> vehicles = vehicleService.getVehiclesByStatus(status, pageable);
        return ResponseEntity.ok(ApiResult.success("Vehicles retrieved successfully", vehicles));
    }

    @Operation(summary = "Search vehicle by vehicleId", description = "Returns a vehicle by its custom vehicleId.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle found"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/search/vehicleId")
    public ResponseEntity<ApiResult<VehicleResponse>> searchByVehicleId(
            @RequestParam @Parameter(description = "Custom vehicle ID") String vehicleId) {
        log.info("Received request to search vehicle by vehicleId: {}", vehicleId);
        VehicleResponse response = vehicleService.getVehicleByVehicleId(vehicleId);
        return ResponseEntity.ok(ApiResult.success("Vehicle found", response));
    }

    @Operation(summary = "Search vehicle by VIN", description = "Returns a vehicle by its VIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle found"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/search/vin")
    public ResponseEntity<ApiResult<VehicleResponse>> searchByVin(
            @RequestParam @Parameter(description = "Vehicle Identification Number") String vin) {
        log.info("Received request to search vehicle by VIN: {}", vin);
        VehicleResponse response = vehicleService.getVehicleByVin(vin);
        return ResponseEntity.ok(ApiResult.success("Vehicle found", response));
    }
}