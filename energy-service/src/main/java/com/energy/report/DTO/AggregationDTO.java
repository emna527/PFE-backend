package com.energy.report.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
//AggregationDTO lui existe pour retourner les données des graphiques (label + totalKwh)— journalier, hebdo, mensuel, annuel utilisent tous le même DTO, seul le label change ("Lun", "Semaine 3", "Jan", "2024").
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AggregationDTO {
    private String label;        // date, semaine, mois, année
    private Double totalKwh;
    private Double totalCostEur;
    private Double avgKwh;
    private Double carbonFootprint;
}