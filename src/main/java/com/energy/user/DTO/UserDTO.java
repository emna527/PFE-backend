package com.energy.user.DTO;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
	  private Long id;
	  private String nomComplet;
	  private String email;
	  private String role;
	  private String tel;
	  private String telegram;
	  private Long zoneId;
	  private String siteName;
	  private String areaName;
	

}
