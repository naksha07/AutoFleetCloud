package com.autofleet.autofleetcloud.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertStatisticsResponse {
    private long critical;
    private long high;
    private long medium;
    private long low;
    private long resolved;
}