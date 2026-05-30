package com.energy.user.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class PasswordResetDTO {

	 @Data
	    public static class SendCodeRequest {
	        @NotBlank @Email
	        private String email;
	    }
	 
	    // ─── Request: verify the 6-digit code ──────────────────────────────────────
	    @Data
	    public static class VerifyCodeRequest {
	        @NotBlank @Email
	        private String email;
	 
	        @NotBlank @Size(min = 6, max = 6)
	        private String code;
	    }
	 
	    // ─── Request: set new password ─────────────────────────────────────────────
	    @Data
	    public static class ResetPasswordRequest {
	        @NotBlank @Email
	        private String email;
	 
	        @NotBlank @Size(min = 6, max = 6)
	        private String code;
	 
	        @NotBlank @Size(min = 8)
	        private String newPassword;
	 
	        @NotBlank
	        private String confirmPassword;
	    }
	 
	    // ─── Generic API response ──────────────────────────────────────────────────
	    @Data
	    public static class ApiResponse {
	        private boolean success;
	        private String message;
	 
	        public ApiResponse(boolean success, String message) {
	            this.success = success;
	            this.message = message;
	        }
	    }
}
