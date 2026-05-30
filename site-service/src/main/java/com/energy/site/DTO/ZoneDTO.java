package com.energy.site.DTO;

import lombok.Data;
import java.util.List;

public class ZoneDTO {

    @Data
    public static class ZoneRequest {
        private String  name;
        private Double  surface;
        private Integer nbrPeople;
        private Integer nbrEquipments;
        private Long    sfmAreaId;
        private String  status;
        private Long    siteId;
        private List<EquipmentRequest> equipments;
    }

    @Data
    public static class EquipmentRequest {
        private String  name;
        private String  designation;
        private String  serialNumber;
        private Integer puissanceW;
    }

    @Data
    public static class ZoneFindOrCreateRequest {
        private String  areaName;
        private Long    siteId;
        private Long    sfmAreaId;
        private Double  surface;
        private Integer nbrPeople;
        private Integer nbrDevices;
        private Integer nbrEquipments;
    }

    @Data
    public static class ZoneResponse {
        private Long    areaId;
        private String  areaName;
        private Long    sfmAreaId;
        private Long    siteId;
        private Double  surface;
        private int     nbrPeople;
        private int     nbrDevices;
        private int     nbrEquipments;
        private String  status;
    }
}