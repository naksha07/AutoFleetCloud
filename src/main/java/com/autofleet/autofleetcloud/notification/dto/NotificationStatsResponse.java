package com.autofleet.autofleetcloud.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationStatsResponse {
    private long unread;
    private long read;
    private long critical;
    private long high;
    private long medium;
    private long low;
    private long total;
}