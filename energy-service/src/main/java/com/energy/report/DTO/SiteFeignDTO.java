package com.energy.report.DTO;

import lombok.Data;

@Data
public class SiteFeignDTO {
    private Long   id;
    private String siteName;
    private String address;
    private String type;
    private Double surface;
    private Integer nbrEmployees;
    private Integer totalDevices;
}