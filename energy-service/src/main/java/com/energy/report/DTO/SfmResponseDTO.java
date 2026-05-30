package com.energy.report.DTO;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SfmResponseDTO {

    private String status;
    private String timestamp;
    private String reportId;
    private SiteInfoDTO siteInfo;
    private PeriodDTO period;
    private GlobalConsumptionDTO globalConsumption;
    private List<EquipmentConsumptionDTO> equipmentConsumptions;
    private TrendsDTO trendsComparison;
    private List<AlertDTO> alertsAndAnomalies;
    private List<AreaDTO> areas;
    @JsonProperty("areaInfo")
    private AreaInfoDTO areaInfo;


    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SiteInfoDTO {
        private Long siteId;
        private String siteName;
        private String address;
        private String type;
        private Double surface;
        private Integer totalDevices;
        private Integer nbrEmployees;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    
    public static class AreaInfoDTO {
        private Long areaId;
        private String areaName;
        private Long siteId;
        private String siteName;
        private Double surface;
        private Integer nbrEquipments;
        private Integer nbrPeople;
        private Integer totalDevices;
    }
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AreaDTO {
        private Long id;
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PeriodDTO {
        private String startDate;
        private String endDate;
        private Integer durationDays;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GlobalConsumptionDTO {
        private Double totalKwh;
        private Double totalCostEur;
        private Double costPerKwh;
        private Double carbonFootprintKgCo2;
        private Double avgDailyKwh;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EquipmentConsumptionDTO {
        private String equipmentName;
        private String designation;
        private String serialNumber;
        private Double consumptionKwh;
        private Double percentage;
        private Double costEur;
        private String status;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TrendsDTO {
        private ChangeDTO vsLastMonth;
        private ChangeDTO vsLastYear;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ChangeDTO {
            private String consumptionChange;
            private String costChange;
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AlertDTO {
        private String type;
        private String severity;
        private String date;
        private String equipment;
        private String description;
        private String recommendation;
    }
}