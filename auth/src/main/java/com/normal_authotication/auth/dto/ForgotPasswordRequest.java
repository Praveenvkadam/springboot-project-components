package com.normal_authotication.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ForgotPasswordRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
                message = "Password must contain at least one uppercase, lowercase, digit, and special character"
        )
        String newPassword,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword

) {
        public ForgotPasswordRequest {
                if (newPassword != null && confirmPassword != null && !newPassword.equals(confirmPassword)) {
                        throw new IllegalArgumentException("Passwords do not match");
                }
        }
}