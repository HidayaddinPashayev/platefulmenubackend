package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for login response containing JWT token and user info
 * Multi-tenant architecture: tenant information is included in JWT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String email; // Changed from username to email
    private Long userId;
    private String role;
    private Long restaurantId; // Mandatory for both SUPERADMIN and ADMIN
    private Long branchId; // Only for ADMIN, null for SUPERADMIN
    private String restaurantName;
    private List<String> permissions; // Permissions based on role
}

