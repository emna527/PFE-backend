package com.energy.report.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.energy.report.DTO.SiteFeignDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "consommations", indexes = {
    @Index(name = "idx_site_date", columnList = "site_id, date_consommation"),
    @Index(name = "idx_zone_date", columnList = "zone_id, date_consommation")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Consommation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Données de consommation ────────────────────────────────────
    @Column(name = "total_kwh", nullable = false)
    private Double totalKwh;

    @Column(name = "total_cost_eur")
    private Double totalCostEur;

    @Column(name = "cost_per_kwh")
    private Double costPerKwh;

    @Column(name = "carbon_footprint_kg_co2")
    private Double carbonFootprintKgCo2;

    @Column(name = "avg_daily_kwh")
    private Double avgDailyKwh;

    // ── Période ────────────────────────────────────────────────────
    @Column(name = "date_consommation", nullable = false)
    private LocalDate dateConsommation;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_periode", nullable = false)
    private TypePeriode typePeriode; // JOURNALIER, HEBDOMADAIRE, MENSUEL, ANNUEL

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;


    // ── Relations ──────────────────────────────────────────────────
    @Column(name = "site_id", nullable = false)
    private long siteId;

 // @ManyToOne Zone remplacé par Long — FK zone_id conservée en base
    @Column(name = "zone_id")
    private Long zoneId;

    // ── Enum TypePeriode ───────────────────────────────────────────
    public enum TypePeriode {
        JOURNALIER,
        HEBDOMADAIRE,
        MENSUEL,
        ANNUEL
    }
}