package com.energy.report.dto;

import com.energy.report.entity.Reclamation.ReclamationType;

import lombok.Data;

@Data
public class CreateReclamationDTO {
	 private ReclamationType type;
	    private String description;

}
