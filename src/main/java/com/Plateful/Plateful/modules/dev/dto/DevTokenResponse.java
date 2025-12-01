package com.Plateful.Plateful.modules.dev.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for Dev Mode token generation
 * Multi-tenant architecture: Uses email instead of username
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DevTokenResponse {
    private String token;
    private String email; // Multi-tenant: Changed from username to email
    private Long userId;
    private String role;
    private Long restaurantId;
    private Long branchId;
    private String message;
}

