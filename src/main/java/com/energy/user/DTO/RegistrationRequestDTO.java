package com.energy.user.DTO;

import lombok.Data;

@Data
public class RegistrationRequestDTO {
    private Long id;
    private String nomComplet;
    private String email;
    private String tel;
    private String telegram;
    private String areaName;
    private String status;
}