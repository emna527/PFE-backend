package com.energy.report.DTO;

import lombok.Data;
//ZoneFeignDTO est le DTO utilisé par energy-service pour désérialiser 
//la réponse JSON qu'il reçoit de zone-service via Feign.

public class ZoneFeignDTO {
	   @Data
	    public static class ZoneResponse {
	        private Long   id;        // = areaId (@JsonProperty du zone-service)
	        private String areaName;
	        private Long   sfmAreaId;
	        private Long   siteId;
	        private Double surface;
	        private int    nbrPeople;
	        private int    nbrDevices;
	        private int    nbrEquipments;
	        private String status;

	        public Long getAreaId() { return id; }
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

}
