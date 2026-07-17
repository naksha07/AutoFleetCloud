package com.autofleet.autofleetcloud.dtc.dto;

import com.autofleet.autofleetcloud.enums.AlertSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DtcRequest {

    @NotBlank(message = "Vehicle ID is required")
    private String vehicleId;

    @NotBlank(message = "DTC code is required")
    private String code;

    private String description;

    @NotNull(message = "Severity is required")
    private AlertSeverity severity;
}