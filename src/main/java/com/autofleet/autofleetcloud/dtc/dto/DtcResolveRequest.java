package com.autofleet.autofleetcloud.dtc.dto;

import com.autofleet.autofleetcloud.enums.DtcStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DtcResolveRequest {

    @NotNull(message = "Status is required")
    private DtcStatus status;
}