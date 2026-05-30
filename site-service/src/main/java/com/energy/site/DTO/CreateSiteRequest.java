package com.energy.site.DTO;

import lombok.Data;
import java.util.List;

@Data
public class CreateSiteRequest {
    private String siteName;
    private String address;
    private String type;
    private Double surface;
    private Integer nbrEmployees;
    private Boolean active;
    private List<ZoneRequest> zones;

    @Data
    public static class ZoneRequest {
        private String name;
        private Double surface;
        private Integer nbrPeople;
        private Integer nbrEquipments;  
        private Integer nbrDevices; 
        private Long sfmAreaId;
        private String  status;
        private List<EquipmentRequest> equipments;
    }

    @Data
    public static class EquipmentRequest {
        private String name;
        private String designation;
        private String serialNumber; 
        private Integer puissanceW;
     
    }
}

