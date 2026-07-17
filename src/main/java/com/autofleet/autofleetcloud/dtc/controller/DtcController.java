package com.autofleet.autofleetcloud.dtc.controller;

import com.autofleet.autofleetcloud.common.response.ApiResult;
import com.autofleet.autofleetcloud.dtc.dto.DtcRequest;
import com.autofleet.autofleetcloud.dtc.dto.DtcResponse;
import com.autofleet.autofleetcloud.dtc.dto.DtcResolveRequest;
import com.autofleet.autofleetcloud.dtc.service.DtcService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dtc")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "DTC", description = "Diagnostic Trouble Code management")
public class DtcController {

    private final DtcService dtcService;

    @Operation(summary = "Create a new DTC (manual)")
    @PostMapping
    public ResponseEntity<ApiResult<DtcResponse>> createDtc(@Valid @RequestBody DtcRequest request) {
        log.info("Manual DTC creation for vehicle: {}", request.getVehicleId());
        DtcResponse response = dtcService.createDtc(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResult.success("DTC created", response));
    }

    @Operation(summary = "Get all DTCs (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResult<Page<DtcResponse>>> getAllDtcs(
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching all DTCs (admin)");
        Page<DtcResponse> dtcs = dtcService.getAllDtcs(pageable);
        return ResponseEntity.ok(ApiResult.success("DTCs retrieved", dtcs));
    }

    @Operation(summary = "Get DTCs for a specific vehicle")
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResult<Page<DtcResponse>>> getDtcsForVehicle(
            @PathVariable String vehicleId,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching DTCs for vehicle: {}", vehicleId);
        Page<DtcResponse> dtcs = dtcService.getDtcsForVehicle(vehicleId, pageable);
        return ResponseEntity.ok(ApiResult.success("DTCs retrieved", dtcs));
    }

    @Operation(summary = "Search DTC by code")
    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResult<DtcResponse>> getDtcByCode(@PathVariable String code) {
        log.info("Searching DTC by code: {}", code);
        DtcResponse response = dtcService.getDtcByCode(code);
        return ResponseEntity.ok(ApiResult.success("DTC found", response));
    }

    @Operation(summary = "Get all active (OPEN) DTCs")
    @GetMapping("/active")
    public ResponseEntity<ApiResult<Page<DtcResponse>>> getActiveDtcs(
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching active DTCs");
        Page<DtcResponse> dtcs = dtcService.getActiveDtcs(pageable);
        return ResponseEntity.ok(ApiResult.success("Active DTCs retrieved", dtcs));
    }

    @Operation(summary = "Resolve a DTC")
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<ApiResult<DtcResponse>> resolveDtc(
            @PathVariable Long id,
            @Valid @RequestBody DtcResolveRequest request) {
        log.info("Resolving DTC with ID: {}", id);
        DtcResponse response = dtcService.resolveDtc(id, request);
        return ResponseEntity.ok(ApiResult.success("DTC resolved", response));
    }

    @Operation(summary = "Delete a DTC (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResult<Void>> deleteDtc(@PathVariable Long id) {
        log.info("Deleting DTC with ID: {}", id);
        dtcService.deleteDtc(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResult.success("DTC deleted"));
    }
}