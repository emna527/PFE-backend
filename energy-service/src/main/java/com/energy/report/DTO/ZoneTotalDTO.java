package com.energy.report.DTO;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder

//ZoneTotalDTO est un objet qui représente le résumé de consommation 
//d'une zone sur une période donnée.
public class ZoneTotalDTO {

    private Long      areaId;
    private String    areaName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double    totalKwh;
    private Double    totalCostEur;
    private Double    carbonFootprintKgCo2;
    private Double    avgDailyKwh;
}