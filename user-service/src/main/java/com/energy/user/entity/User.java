package com.energy.user.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_complet", nullable = false, length = 100)
    private String nomComplet;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Email(message = "Email invalide")
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    private String role = "USER";

<<<<<<< HEAD
 // ✅ Après — syntaxe correcte
    @Column(name = "telegram", columnDefinition = "VARCHAR(255) DEFAULT ''")
=======
    @Column(name = "telegram")
>>>>>>> origin/main
    private String telegram;

    @Column(name = "tel")
    private String tel;

    @Column(name = "zone_id")
    private Long zoneId;

    @Column(name = "site_name")
    private String siteName;

    @Column(name = "area_name")
    private String areaName;
<<<<<<< HEAD
    
   
    @Column(name = "status", nullable = false)
    private String status = "APPROVED";

}
    
    
=======

    @Column(name = "status", nullable = false)
    private String status = "APPROVED";
}
>>>>>>> origin/main
