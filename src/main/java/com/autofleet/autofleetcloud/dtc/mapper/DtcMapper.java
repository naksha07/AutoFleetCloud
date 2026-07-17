package com.autofleet.autofleetcloud.dtc.mapper;

import com.autofleet.autofleetcloud.dtc.dto.DtcResponse;
import com.autofleet.autofleetcloud.entity.DiagnosticTroubleCode;
import org.springframework.stereotype.Component;

@Component
public class DtcMapper {

    public DtcResponse toResponse(DiagnosticTroubleCode dtc) {
        if (dtc == null) return null;
        return DtcResponse.builder()
                .id(dtc.getId())
                .vehicleId(dtc.getVehicle().getVehicleId())
                .code(dtc.getCode())
                .description(dtc.getDescription())
                .severity(dtc.getSeverity())
                .status(dtc.getStatus())
                .timestamp(dtc.getTimestamp())
                .build();
    }
}