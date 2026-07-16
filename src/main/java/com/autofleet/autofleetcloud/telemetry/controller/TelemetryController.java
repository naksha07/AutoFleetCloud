package com.autofleet.autofleetcloud.telemetry.controller;

import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.telemetry.dto.LatestTelemetryResponse;
import com.autofleet.autofleetcloud.telemetry.dto.LocationResponse;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryRequest;
import com.autofleet.autofleetcloud.telemetry.dto.TelemetryResponse;
import com.autofleet.autofleetcloud.telemetry.service.TelemetryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/telemetry")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Telemetry", description = "APIs for ingesting and retrieving vehicle telemetry data")
public class TelemetryController {

    private final TelemetryService telemetryService;

    @Operation(
            summary = "Upload telemetry data",
            description = "Ingests new telemetry data for a specific vehicle."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Telemetry stored successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation failed"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "You don't own this vehicle"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Vehicle not found"
            )
    })
    @PostMapping
    public ResponseEntity<ApiResult<TelemetryResponse>> ingestTelemetry(
            @Valid @RequestBody TelemetryRequest request) {

        log.info("Received telemetry upload for vehicleId: {}", request.getVehicleId());

        TelemetryResponse response = telemetryService.ingestTelemetry(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResult.success("Telemetry ingested successfully", response));
    }

    @Operation(
            summary = "Get latest telemetry",
            description = "Returns the most recent telemetry record for a vehicle."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Latest telemetry retrieved"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "You don't own this vehicle"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Vehicle not found"
            )
    })
    @GetMapping("/latest/{vehicleId}")
    public ResponseEntity<ApiResult<LatestTelemetryResponse>> getLatestTelemetry(
            @PathVariable String vehicleId) {

        log.info("Fetching latest telemetry for vehicleId: {}", vehicleId);

        LatestTelemetryResponse response =
                telemetryService.getLatestTelemetry(vehicleId);

        return ResponseEntity.ok(
                ApiResult.success("Latest telemetry retrieved", response)
        );
    }

    @Operation(
            summary = "Get latest location",
            description = "Returns the most recent location (latitude/longitude) for a vehicle."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Latest location retrieved"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "You don't own this vehicle"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Vehicle not found"
            )
    })
    @GetMapping("/location/{vehicleId}")
    public ResponseEntity<ApiResult<LocationResponse>> getLatestLocation(
            @PathVariable String vehicleId) {

        log.info("Fetching latest location for vehicleId: {}", vehicleId);

        LocationResponse response =
                telemetryService.getLatestLocation(vehicleId);

        return ResponseEntity.ok(
                ApiResult.success("Latest location retrieved", response)
        );
    }

    @Operation(
            summary = "Get telemetry history",
            description = "Returns paginated telemetry history for a vehicle."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Telemetry history retrieved"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "You don't own this vehicle"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Vehicle not found"
            )
    })
    @GetMapping("/history/{vehicleId}")
    public ResponseEntity<ApiResult<Page<TelemetryResponse>>> getTelemetryHistory(
            @PathVariable String vehicleId,
            @PageableDefault(
                    size = 20,
                    sort = "timestamp",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        log.info("Fetching telemetry history for vehicleId: {}", vehicleId);

        Page<TelemetryResponse> history =
                telemetryService.getTelemetryHistory(vehicleId, pageable);

        return ResponseEntity.ok(
                ApiResult.success("Telemetry history retrieved", history)
        );
    }

    @Operation(
            summary = "Get telemetry history within date range",
            description = "Returns telemetry records between two dates."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Telemetry history retrieved"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid date format"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "You don't own this vehicle"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Vehicle not found"
            )
    })
    @GetMapping("/history/{vehicleId}/date-range")
    public ResponseEntity<ApiResult<Page<TelemetryResponse>>> getTelemetryHistoryBetweenDates(
            @PathVariable String vehicleId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime start,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime end,

            @PageableDefault(
                    size = 20,
                    sort = "timestamp",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        log.info(
                "Fetching telemetry history for vehicleId: {} between {} and {}",
                vehicleId,
                start,
                end
        );

        Page<TelemetryResponse> history =
                telemetryService.getTelemetryHistoryBetweenDates(
                        vehicleId,
                        start,
                        end,
                        pageable
                );

        return ResponseEntity.ok(
                ApiResult.success("Telemetry history retrieved", history)
        );
    }
}