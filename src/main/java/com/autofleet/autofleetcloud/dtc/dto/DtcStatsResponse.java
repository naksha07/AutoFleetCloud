package com.autofleet.autofleetcloud.dtc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Diagnostic Trouble Code statistics on the dashboard.
 * Provides counts of DTCs grouped by status and severity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DtcStatsResponse {

    // Count by status
    private long active;       // OPEN DTCs
    private long resolved;     // RESOLVED DTCs

    // Count by severity (active only – can be adjusted)
    private long critical;
    private long high;
    private long medium;
    private long low;

    // Optional: total count
    private long total;
}