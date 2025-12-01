package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for password reset operation.
 * Returns the new temporary password to the superadmin.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordResponse {
    private String status;
    private String message;
    private String newPassword;
    private String adminEmail;
    private Long adminUserId;
}
