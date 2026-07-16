package com.autofleet.autofleetcloud.entity;

import com.autofleet.autofleetcloud.enums.VehicleStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String vehicleId;       // e.g., fleet internal ID

    @Column(unique = true)
    private String vin;             // Vehicle Identification Number (optional)

    private String manufacturer;
    private String model;
    private Integer year;

    @Column(name = "owner_name")
    private String ownerName;

    @Column(name = "registration_number")
    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    private VehicleStatus status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Many Vehicles belong to one User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User owner;

    // One Vehicle has many Telemetry records
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Telemetry> telemetryRecords;

    // One Vehicle has many Alerts
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Alert> alerts;

    // One Vehicle has many DTCs
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DiagnosticTroubleCode> diagnosticTroubleCodes;
}