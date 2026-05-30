package com.energy.report.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "energy_report_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnergyReportHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_name", nullable = false)
    private String siteName;

    @Column(name = "start_date", nullable = false)
    private Long startDate;

    @Column(name = "end_date", nullable = false)
    private Long endDate;

    @Column(name = "total_kwh")
    private Double totalKwh;

    @Column(name = "total_cost_eur")
    private Double totalCostEur;

    @Column(name = "carbon_footprint_kg_co2")
    private Double carbonFootprintKgCo2;

    @Column(name = "avg_daily_kwh")
    private Double avgDailyKwh;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(name = "raw_response", columnDefinition = "MEDIUMTEXT")
    private String rawResponse;

    @Column(name = "fetched_at")
    private LocalDateTime fetchedAt;

    @Column(name = "status")
    private String status;
}