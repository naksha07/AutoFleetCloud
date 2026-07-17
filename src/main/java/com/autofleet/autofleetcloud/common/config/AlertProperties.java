package com.autofleet.autofleetcloud.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "autofleet.alerts")
@Getter
@Setter
public class AlertProperties {
    private int overspeedThreshold = 120;
    private int engineTempThreshold = 105;
    private int lowFuelThreshold = 15;
    private int lowBatteryThreshold = 20;
    private int highRpmThreshold = 6000;
}