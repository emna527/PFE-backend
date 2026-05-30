package com.energy.user.DTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class RegisterDTO {
	private String email;
	private String nomComplet;
	private String password;
	private String telegram;
	private String tel;
	private Long zoneId;
	private String siteName;
	private String areaName;
}
