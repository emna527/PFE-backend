package com.energy.report.dto;

import com.energy.report.entity.Reclamation.ReclamationStatus;

import lombok.Data;
@Data
public class UpdateReclamationDTO {

	private ReclamationStatus status;
    private String adminNote;
}
