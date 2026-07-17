package com.autofleet.autofleetcloud.alert.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertResolveRequest {
    private String resolutionNote; // optional
}