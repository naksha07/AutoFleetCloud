package com.autofleet.autofleetcloud.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "telemetry")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Telemetry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double speed;
    private Double engineTemperature;
    private Double batteryPercentage;
    private Double fuelPercentage;
    private Integer rpm;
    private Double latitude;
    private Double longitude;
    private Double odometer;
    private LocalDateTime timestamp;

    // Many Telemetry records belong to one Vehicle
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;
}