package com.energy.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.energy.user.entity.PasswordResetToken;

import jakarta.transaction.Transactional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
		 
	    Optional<PasswordResetToken> findTopByEmailAndUsedFalseOrderByExpiresAtDesc(String email);
	 
	    @Modifying
	    @Transactional
	    @Query("DELETE FROM PasswordResetToken t WHERE t.email = :email")
	    void deleteAllByEmail(String email);
	}
