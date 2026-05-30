package com.energy.report.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name ="reclamations")
@Data
public class Reclamation {
	
	 @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    private Long userId;
	    private String nomComplet;
	    private String email;
	    private String zoneName;
	    private String siteName;

	    @Enumerated(EnumType.STRING)
	    private ReclamationType type;

	    @Column(length = 1000)
	    private String description;

	    @Enumerated(EnumType.STRING)
	    private ReclamationStatus status = ReclamationStatus.EN_ATTENTE;

	    private LocalDateTime createdAt = LocalDateTime.now();
	    private LocalDateTime resolvedAt;
	    private String adminNote; 

	
	public enum ReclamationType { CONSO_ANORMALE, FUITE_EQUIPEMENT, AUTRE }
	public enum ReclamationStatus { EN_ATTENTE, EN_COURS, RESOLUE, REJETEE }



}
