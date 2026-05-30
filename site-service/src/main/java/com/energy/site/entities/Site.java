package com.energy.site.entities;


import jakarta.persistence.*;
import lombok.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "sites")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_name", nullable = false, unique = true)
    private String siteName;

    @Column(name = "address")
    private String address;

    @Column(name = "type")
    private String type;

    @Column(name = "surface")
    private Double surface; 

    @Column(name = "total_devices")
    private Integer totalDevices;

    @Column(name = "nbr_employees")
    private Integer nbrEmployees;
    
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;
   
    // ← remplace @ManyToOne Site
    @Column(name = "consommation_id")
    private Long consommationId;
}

