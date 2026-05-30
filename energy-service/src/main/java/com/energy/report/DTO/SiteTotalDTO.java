package com.energy.report.DTO;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SiteTotalDTO {

	private String siteName;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalKwh;
    private double totalCostEur;
    private double avgDailyKwh;
    private List<ZoneTotalDTO> zonesBreakdown;

}
