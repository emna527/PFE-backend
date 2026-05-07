package com.energy.user.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.energy.user.DTO.PasswordResetDTO.ApiResponse;
import com.energy.user.DTO.PasswordResetDTO.ResetPasswordRequest;
import com.energy.user.DTO.PasswordResetDTO.SendCodeRequest;
import com.energy.user.DTO.PasswordResetDTO.VerifyCodeRequest;
import com.energy.user.service.PasswordResetService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth/password-reset")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class PasswordResetController {
	
	 private final PasswordResetService service;
	 
	    /**
	     * POST /api/auth/password-reset/send-code
	     * Body: { "email": "user@example.com" }
	     */
	    @PostMapping("/send-code")
	    public ResponseEntity<ApiResponse> sendCode(@Valid @RequestBody SendCodeRequest req) {
	        return ResponseEntity.ok(service.sendCode(req));
	    }
	 
	    /**
	     * POST /api/auth/password-reset/verify-code
	     * Body: { "email": "...", "code": "123456" }
	     */
	    @PostMapping("/verify-code")
	    public ResponseEntity<ApiResponse> verifyCode(@Valid @RequestBody VerifyCodeRequest req) {
	        return ResponseEntity.ok(service.verifyCode(req));
	    }
	 
	    /**
	     * POST /api/auth/password-reset/reset
	     * Body: { "email": "...", "code": "123456", "newPassword": "...", "confirmPassword": "..." }
	     */
	    @PostMapping("/reset")
	    public ResponseEntity<ApiResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
	        return ResponseEntity.ok(service.resetPassword(req));
	    }
	 
	    // ── Global exception handler for this controller ─────────────────────────
	    @ExceptionHandler(IllegalArgumentException.class)
	    public ResponseEntity<ApiResponse> handleIllegalArg(IllegalArgumentException ex) {
	        return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
	    }
}
