package com.autofleet.autofleetcloud.dtc.dto;

import com.autofleet.autofleetcloud.enums.AlertSeverity;
import com.autofleet.autofleetcloud.enums.DtcStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DtcResponse {
    private Long id;
    private String vehicleId;
    private String code;
    private String description;
    private AlertSeverity severity;
    private DtcStatus status;
    private LocalDateTime timestamp;
}