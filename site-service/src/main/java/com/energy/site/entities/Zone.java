package com.energy.site.entities;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "zones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Zone {

    @Id
    @Column(name = "area_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Long areaId;

    @Column(name = "zone_name", nullable = false)
    private String areaName;

    @Column(name = "nombre_Equipments")
    private int nbrEquipments;

    @Column(name = "nombre_people")
    private int nbrPeople;

    @Column(name = "nombre_devices")
    private int nbrDevices;

    @Column(name = "sfm_area_id")
    private Long sfmAreaId;

    @Column(name = "surface")
    private Double surface;

    @Column(name = "status")
    @Builder.Default
    private String status = "ACTIVE";

    // ← remplace @ManyToOne Site
    @Column(name = "site_id")
    private Long siteId;

    @OneToMany(mappedBy = "zone", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Equipment> equipments;
}