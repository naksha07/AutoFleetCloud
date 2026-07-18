package com.autofleet.autofleetcloud.maintenance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceStatsResponse {
    private long pending;
    private long completed;
    private long overdue;
    private long total;
}