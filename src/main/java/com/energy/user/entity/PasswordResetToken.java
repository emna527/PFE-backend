package com.energy.user.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name= "password_reset_tokens")
public class PasswordResetToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	 
    @Column(nullable = false)
    private String email;
 
    @Column(nullable = false, length = 6)
    private String code;
 
    @Column(nullable = false)
    private LocalDateTime expiresAt;
 
    @Column(nullable = false)
    private boolean used = false;
 
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
